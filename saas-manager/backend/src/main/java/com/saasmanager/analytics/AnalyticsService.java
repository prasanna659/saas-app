package com.saasmanager.analytics;

import com.saasmanager.analytics.dto.RoiRow;
import com.saasmanager.analytics.dto.SavingsOpportunity;
import com.saasmanager.analytics.dto.SpendSlice;
import com.saasmanager.analytics.dto.SpendTotalsResponse;
import com.saasmanager.analytics.dto.SpendTrendPoint;
import com.saasmanager.domain.enums.BillingCycle;
import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.repo.SpendHistoryRepository;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.security.CurrentUser;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {
  private final SubscriptionRepository subscriptionRepository;
  private final SpendHistoryRepository spendHistoryRepository;

  public AnalyticsService(SubscriptionRepository subscriptionRepository, SpendHistoryRepository spendHistoryRepository) {
    this.subscriptionRepository = subscriptionRepository;
    this.spendHistoryRepository = spendHistoryRepository;
  }

  @Transactional(readOnly = true)
  public SpendTotalsResponse totalSpend(String currency) {
    Long orgId = CurrentUser.require().orgId();
    List<Subscription> subs = subscriptionRepository.findAllByOrganization_Id(orgId);
    BigDecimal monthly = BigDecimal.ZERO;
    BigDecimal annual = BigDecimal.ZERO;
    for (Subscription s : subs) {
      BigDecimal c = s.getCost() == null ? BigDecimal.ZERO : s.getCost();
      if (s.getBillingCycle() == BillingCycle.MONTHLY) {
        monthly = monthly.add(c);
        annual = annual.add(c.multiply(BigDecimal.valueOf(12)));
      } else {
        annual = annual.add(c);
        monthly = monthly.add(c.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP));
      }
    }
    return new SpendTotalsResponse(monthly, annual, currency);
  }

  @Transactional(readOnly = true)
  public List<SpendSlice> spendByCategory() {
    Long orgId = CurrentUser.require().orgId();
    Map<String, BigDecimal> sums = subscriptionRepository.findAllByOrganization_Id(orgId).stream()
        .collect(Collectors.groupingBy(
            Subscription::getCategory,
            Collectors.mapping(s -> s.getCost() == null ? BigDecimal.ZERO : s.getCost(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
        ));
    return sums.entrySet().stream()
        .map(e -> new SpendSlice(e.getKey(), e.getValue()))
        .sorted(Comparator.comparing(SpendSlice::amount).reversed())
        .toList();
  }

  @Transactional(readOnly = true)
  public List<SpendSlice> spendByVendor() {
    Long orgId = CurrentUser.require().orgId();
    Map<String, BigDecimal> sums = subscriptionRepository.findAllByOrganization_Id(orgId).stream()
        .collect(Collectors.groupingBy(
            s -> s.getVendor() == null ? "Unassigned" : s.getVendor().getName(),
            Collectors.mapping(s -> s.getCost() == null ? BigDecimal.ZERO : s.getCost(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
        ));
    return sums.entrySet().stream()
        .map(e -> new SpendSlice(e.getKey(), e.getValue()))
        .sorted(Comparator.comparing(SpendSlice::amount).reversed())
        .toList();
  }

  @Transactional(readOnly = true)
  public List<SpendTrendPoint> spendTrend12m() {
    Long orgId = CurrentUser.require().orgId();
    YearMonth thisMonth = YearMonth.now();
    YearMonth start = thisMonth.minusMonths(11);
    LocalDate from = start.atDay(1);
    LocalDate to = thisMonth.atEndOfMonth();

    var items = spendHistoryRepository.findOrgSpendBetween(orgId, from, to);
    Map<YearMonth, BigDecimal> byMonth = items.stream()
        .collect(Collectors.groupingBy(
            sh -> YearMonth.from(sh.getBillingDate()),
            Collectors.mapping(sh -> sh.getAmount() == null ? BigDecimal.ZERO : sh.getAmount(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
        ));

    List<SpendTrendPoint> points = new ArrayList<>();
    for (int i = 0; i < 12; i++) {
      YearMonth ym = start.plusMonths(i);
      BigDecimal amt = byMonth.getOrDefault(ym, BigDecimal.ZERO);
      points.add(new SpendTrendPoint(ym.toString(), amt));
    }
    return points;
  }

  @Transactional(readOnly = true)
  public List<RoiRow> roi() {
    Long orgId = CurrentUser.require().orgId();
    return subscriptionRepository.findAllByOrganization_Id(orgId).stream().map(s -> {
      int used = s.getSeatsUsed() == null ? 0 : s.getSeatsUsed();
      BigDecimal cost = s.getCost() == null ? BigDecimal.ZERO : s.getCost();
      BigDecimal costPerUsed = used <= 0 ? cost : cost.divide(BigDecimal.valueOf(used), 4, RoundingMode.HALF_UP);
      return new RoiRow(
          s.getId(),
          s.getToolName(),
          s.getSeatsTotal(),
          s.getSeatsUsed(),
          s.utilizationPercent(),
          cost,
          s.getCurrency(),
          costPerUsed
      );
    }).sorted(Comparator.comparing(RoiRow::utilizationPercent)).toList();
  }

  @Transactional(readOnly = true)
  public List<SavingsOpportunity> savingsOpportunities() {
    Long orgId = CurrentUser.require().orgId();
    return subscriptionRepository.findUnderutilized(orgId).stream()
        .map(s -> new SavingsOpportunity(s.getId(), s.getToolName(), "Underutilized licenses (<50% seats used)", s.utilizationPercent()))
        .sorted(Comparator.comparing(SavingsOpportunity::utilizationPercent))
        .toList();
  }
}

