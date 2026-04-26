package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.SpendHistory;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpendHistoryRepository extends JpaRepository<SpendHistory, Long> {
  List<SpendHistory> findAllBySubscription_IdOrderByBillingDateAsc(Long subscriptionId);

  @Query("select sh from SpendHistory sh where sh.subscription.organization.id = :orgId and sh.billingDate between :from and :to")
  List<SpendHistory> findOrgSpendBetween(@Param("orgId") Long orgId, @Param("from") LocalDate from, @Param("to") LocalDate to);
}

