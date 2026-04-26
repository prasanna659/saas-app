package com.saasmanager.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasmanager.domain.model.AiSuggestion;
import com.saasmanager.domain.model.Organization;
import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.repo.AiSuggestionRepository;
import com.saasmanager.domain.repo.OrganizationRepository;
import com.saasmanager.domain.repo.SpendHistoryRepository;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.security.CurrentUser;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;
import reactor.core.publisher.Mono;

@Service
public class AiService {
  private final AnthropicClient anthropic;
  private final AiRateLimiter rateLimiter;
  private final SubscriptionRepository subscriptionRepository;
  private final SpendHistoryRepository spendHistoryRepository;
  private final AiSuggestionRepository aiSuggestionRepository;
  private final OrganizationRepository organizationRepository;
  private final ObjectMapper om = new ObjectMapper();

  public AiService(
      AnthropicClient anthropic,
      AiRateLimiter rateLimiter,
      SubscriptionRepository subscriptionRepository,
      SpendHistoryRepository spendHistoryRepository,
      AiSuggestionRepository aiSuggestionRepository,
      OrganizationRepository organizationRepository
  ) {
    this.anthropic = anthropic;
    this.rateLimiter = rateLimiter;
    this.subscriptionRepository = subscriptionRepository;
    this.spendHistoryRepository = spendHistoryRepository;
    this.aiSuggestionRepository = aiSuggestionRepository;
    this.organizationRepository = organizationRepository;
  }

  public Mono<String> chat(String message) {
    var cu = CurrentUser.require();
    guardRate("chat", cu.id());
    List<Subscription> subs = subscriptionRepository.findAllByOrganization_Id(cu.orgId());
    String json = safeJson(subs.stream().map(this::subSummary).toList());
    String system = "You are a SaaS subscription assistant. The following is the user's subscription data as JSON. Answer the user's question accurately and concisely.\n\n" + json;
    return anthropic.message(system, message);
  }

  @Transactional
  public Mono<List<AiSuggestion>> optimize(boolean includeSpendHistory) {
    var cu = CurrentUser.require();
    guardRate("optimize", cu.id());
    Long orgId = cu.orgId();

    List<Subscription> subs = subscriptionRepository.findAllByOrganization_Id(orgId);
    List<Map<String, Object>> payload = subs.stream().map(this::subSummary).toList();
    Map<String, Object> ctx = new HashMap<>();
    ctx.put("subscriptions", payload);
    if (includeSpendHistory) {
      YearMonth start = YearMonth.now().minusMonths(11);
      LocalDate from = start.atDay(1);
      LocalDate to = YearMonth.now().atEndOfMonth();
      ctx.put("spendHistory", spendHistoryRepository.findOrgSpendBetween(orgId, from, to));
    }

    String prompt = """
Analyze this subscription list. Identify:
1) Duplicate tools in the same category
2) Underutilized licenses (usage < 50%)
3) Cost-saving opportunities and alternatives

Return a JSON array of suggestions with fields:
- type
- message
- affected_subscription_id (nullable)
- estimated_savings (string)
""";

    String system = "You are an optimizer for SaaS subscription spend. Use only the provided JSON data.";
    String user = prompt + "\n\nDATA:\n" + safeJson(ctx);

    return anthropic.message(system, user).map(text -> storeSuggestions(orgId, text));
  }

  public Mono<String> categorizeTool(String toolName) {
    var cu = CurrentUser.require();
    guardRate("categorize", cu.id());
    String system = "You categorize SaaS tools into a short category label (e.g., CRM, DevOps, Design, HR, Finance, Security). Return only the category.";
    String user = "Tool name: " + toolName;
    return anthropic.message(system, user).map(String::trim);
  }

  public Mono<String> anomalyDetect(Long subscriptionId) {
    var cu = CurrentUser.require();
    guardRate("anomaly", cu.id());
    Subscription sub = subscriptionRepository.findByIdAndOrganization_Id(subscriptionId, cu.orgId())
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    var sh = spendHistoryRepository.findAllBySubscription_IdOrderByBillingDateAsc(subscriptionId);
    String system = "You detect spend anomalies. Given spend history, flag months where spend deviates >30% from average. Return JSON array with fields month, amount, deviation_percent, explanation.";
    String user = "Subscription: " + sub.getToolName() + "\nSpend history JSON:\n" + safeJson(sh);
    return anthropic.message(system, user);
  }

  @Transactional(readOnly = true)
  public List<AiSuggestion> latestInsights() {
    Long orgId = CurrentUser.require().orgId();
    return aiSuggestionRepository.findTop10ByOrganization_IdOrderByCreatedAtDesc(orgId);
  }

  @Transactional(readOnly = true)
  public List<AiSuggestion> forSubscription(Long subscriptionId) {
    Long orgId = CurrentUser.require().orgId();
    return aiSuggestionRepository.findAllByOrganization_IdAndRelatedSubscription_IdOrderByCreatedAtDesc(orgId, subscriptionId);
  }

  private void guardRate(String endpoint, Long userId) {
    String key = endpoint + ":" + userId;
    if (!rateLimiter.tryConsume(key)) {
      throw new ErrorResponseException(HttpStatus.TOO_MANY_REQUESTS,
          org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, "AI rate limit exceeded (20 requests/minute)"), null);
    }
  }

  private List<AiSuggestion> storeSuggestions(Long orgId, String modelText) {
    Organization org = organizationRepository.findById(orgId).orElseThrow();
    try {
      List<Map<String, Object>> items = om.readValue(modelText, new TypeReference<>() {});
      return items.stream().map(it -> {
        AiSuggestion s = new AiSuggestion();
        s.setOrganization(org);
        s.setSuggestionType(String.valueOf(it.getOrDefault("type", "OPTIMIZE")));
        s.setMessage(String.valueOf(it.getOrDefault("message", modelText)));
        Object sid = it.get("affected_subscription_id");
        if (sid != null) {
          try {
            Long subId = Long.valueOf(String.valueOf(sid));
            subscriptionRepository.findByIdAndOrganization_Id(subId, orgId).ifPresent(s::setRelatedSubscription);
          } catch (Exception ignored) {}
        }
        Object savings = it.get("estimated_savings");
        if (savings != null) s.setEstimatedSavings(String.valueOf(savings));
        return aiSuggestionRepository.save(s);
      }).toList();
    } catch (Exception e) {
      AiSuggestion s = new AiSuggestion();
      s.setOrganization(org);
      s.setSuggestionType("OPTIMIZE_RAW");
      s.setMessage(modelText);
      return List.of(aiSuggestionRepository.save(s));
    }
  }

  private Map<String, Object> subSummary(Subscription s) {
    Map<String, Object> m = new HashMap<>();
    m.put("id", s.getId());
    m.put("tool_name", s.getToolName());
    m.put("vendor", s.getVendor() == null ? null : s.getVendor().getName());
    m.put("category", s.getCategory());
    m.put("status", s.getStatus().name());
    m.put("billing_cycle", s.getBillingCycle().name());
    m.put("cost", s.getCost());
    m.put("currency", s.getCurrency());
    m.put("seats_total", s.getSeatsTotal());
    m.put("seats_used", s.getSeatsUsed());
    m.put("renewal_date", s.getRenewalDate());
    m.put("department", s.getDepartment());
    m.put("utilization_percent", s.utilizationPercent());
    return m;
  }

  private String safeJson(Object o) {
    try {
      return om.writerWithDefaultPrettyPrinter().writeValueAsString(o);
    } catch (Exception e) {
      return String.valueOf(o);
    }
  }
}

