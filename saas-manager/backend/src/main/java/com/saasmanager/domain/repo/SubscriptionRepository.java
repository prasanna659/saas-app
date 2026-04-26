package com.saasmanager.domain.repo;

import com.saasmanager.domain.enums.SubscriptionStatus;
import com.saasmanager.domain.model.Subscription;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
  List<Subscription> findAllByOrganization_Id(Long orgId);
  Optional<Subscription> findByIdAndOrganization_Id(Long id, Long orgId);

  @Query("select s from Subscription s where s.organization.id = :orgId and s.renewalDate is not null and s.renewalDate between :from and :to")
  List<Subscription> findExpiringBetween(@Param("orgId") Long orgId, @Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("select s from Subscription s where s.organization.id = :orgId and s.seatsTotal > 0 and (s.seatsUsed * 1.0 / s.seatsTotal) < 0.5")
  List<Subscription> findUnderutilized(@Param("orgId") Long orgId);

  long countByOrganization_Id(Long orgId);

  long countByOrganization_IdAndStatus(Long orgId, SubscriptionStatus status);
}

