package com.saasmanager.subscription;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasmanager.domain.model.AuditLog;
import com.saasmanager.domain.model.Organization;
import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.model.User;
import com.saasmanager.domain.model.Vendor;
import com.saasmanager.domain.repo.AuditLogRepository;
import com.saasmanager.domain.repo.OrganizationRepository;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.domain.repo.UserRepository;
import com.saasmanager.domain.repo.VendorRepository;
import com.saasmanager.security.CurrentUser;
import com.saasmanager.subscription.dto.SubscriptionRequest;
import com.saasmanager.subscription.dto.SubscriptionResponse;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;

@Service
public class SubscriptionService {
  private final SubscriptionRepository subscriptionRepository;
  private final VendorRepository vendorRepository;
  private final OrganizationRepository organizationRepository;
  private final UserRepository userRepository;
  private final AuditLogRepository auditLogRepository;
  private final ObjectMapper om = new ObjectMapper();

  public SubscriptionService(
      SubscriptionRepository subscriptionRepository,
      VendorRepository vendorRepository,
      OrganizationRepository organizationRepository,
      UserRepository userRepository,
      AuditLogRepository auditLogRepository
  ) {
    this.subscriptionRepository = subscriptionRepository;
    this.vendorRepository = vendorRepository;
    this.organizationRepository = organizationRepository;
    this.userRepository = userRepository;
    this.auditLogRepository = auditLogRepository;
  }

  @Transactional(readOnly = true)
  public List<SubscriptionResponse> list() {
    Long orgId = CurrentUser.require().orgId();
    return subscriptionRepository.findAllByOrganization_Id(orgId).stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public SubscriptionResponse get(Long id) {
    Long orgId = CurrentUser.require().orgId();
    Subscription s = subscriptionRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    return toResponse(s);
  }

  @Transactional
  public SubscriptionResponse create(SubscriptionRequest req) {
    var cu = CurrentUser.require();
    Organization org = organizationRepository.findById(cu.orgId()).orElseThrow();
    User creator = userRepository.findById(cu.id()).orElseThrow();

    Subscription s = new Subscription();
    s.setOrganization(org);
    apply(req, s);
    s.setCreatedBy(creator);
    s.touchUpdatedAt();
    subscriptionRepository.save(s);
    audit("CREATE", "Subscription", s.getId(), null, safeJson(toResponse(s)));
    return toResponse(s);
  }

  @Transactional
  public SubscriptionResponse update(Long id, SubscriptionRequest req) {
    Long orgId = CurrentUser.require().orgId();
    Subscription s = subscriptionRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    String old = safeJson(toResponse(s));
    apply(req, s);
    s.touchUpdatedAt();
    subscriptionRepository.save(s);
    audit("UPDATE", "Subscription", s.getId(), old, safeJson(toResponse(s)));
    return toResponse(s);
  }

  @Transactional
  public void delete(Long id) {
    Long orgId = CurrentUser.require().orgId();
    Subscription s = subscriptionRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    audit("DELETE", "Subscription", s.getId(), safeJson(toResponse(s)), null);
    subscriptionRepository.delete(s);
  }

  @Transactional
  public SubscriptionResponse patchStatus(Long id, com.saasmanager.domain.enums.SubscriptionStatus status) {
    Long orgId = CurrentUser.require().orgId();
    Subscription s = subscriptionRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    String old = safeJson(Map.of("status", s.getStatus().name()));
    s.setStatus(status);
    s.touchUpdatedAt();
    subscriptionRepository.save(s);
    audit("PATCH_STATUS", "Subscription", s.getId(), old, safeJson(Map.of("status", status.name())));
    return toResponse(s);
  }

  @Transactional(readOnly = true)
  public List<SubscriptionResponse> expiringSoon(int days) {
    Long orgId = CurrentUser.require().orgId();
    LocalDate now = LocalDate.now();
    return subscriptionRepository.findExpiringBetween(orgId, now, now.plusDays(days))
        .stream()
        .sorted(Comparator.comparing(Subscription::getRenewalDate, Comparator.nullsLast(Comparator.naturalOrder())))
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public Map<String, Long> byCategoryCounts() {
    Long orgId = CurrentUser.require().orgId();
    return subscriptionRepository.findAllByOrganization_Id(orgId).stream()
        .collect(Collectors.groupingBy(Subscription::getCategory, Collectors.counting()));
  }

  @Transactional(readOnly = true)
  public List<SubscriptionResponse> underutilized() {
    Long orgId = CurrentUser.require().orgId();
    return subscriptionRepository.findUnderutilized(orgId).stream().map(this::toResponse).toList();
  }

  private void apply(SubscriptionRequest req, Subscription s) {
    s.setToolName(req.toolName().trim());
    s.setCategory(req.category().trim());
    s.setStatus(req.status());
    s.setBillingCycle(req.billingCycle());
    s.setCost(req.cost());
    s.setCurrency(req.currency().trim().toUpperCase());
    s.setSeatsTotal(req.seatsTotal());
    s.setSeatsUsed(req.seatsUsed());
    s.setStartDate(req.startDate());
    s.setRenewalDate(req.renewalDate());
    s.setNotes(req.notes());
    s.setDepartment(req.department());
    if (req.vendorId() == null) {
      s.setVendor(null);
    } else {
      Vendor v = vendorRepository.findByIdAndOrganization_Id(req.vendorId(), s.getOrganization().getId())
          .orElseThrow(() -> new ErrorResponseException(HttpStatus.BAD_REQUEST,
              org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid vendorId"), null));
      s.setVendor(v);
    }
  }

  private SubscriptionResponse toResponse(Subscription s) {
    return new SubscriptionResponse(
        s.getId(),
        s.getOrganization().getId(),
        s.getToolName(),
        s.getVendor() == null ? null : s.getVendor().getId(),
        s.getVendor() == null ? null : s.getVendor().getName(),
        s.getCategory(),
        s.getStatus(),
        s.getBillingCycle(),
        s.getCost(),
        s.getCurrency(),
        s.getSeatsTotal(),
        s.getSeatsUsed(),
        s.utilizationPercent(),
        s.getStartDate(),
        s.getRenewalDate(),
        s.getNotes(),
        s.getDepartment(),
        s.getCreatedAt(),
        s.getUpdatedAt()
    );
  }

  private void audit(String action, String entityType, Object entityId, String oldValue, String newValue) {
    var cu = CurrentUser.require();
    AuditLog al = new AuditLog();
    Organization org = organizationRepository.findById(cu.orgId()).orElseThrow();
    al.setOrganization(org);
    al.setUser(userRepository.findById(cu.id()).orElse(null));
    al.setAction(action);
    al.setEntityType(entityType);
    al.setEntityId(entityId == null ? null : String.valueOf(entityId));
    al.setOldValue(oldValue);
    al.setNewValue(newValue);
    auditLogRepository.save(al);
  }

  private String safeJson(Object o) {
    if (o == null) return null;
    try {
      return om.writeValueAsString(o);
    } catch (JsonProcessingException e) {
      return String.valueOf(o);
    }
  }
}

