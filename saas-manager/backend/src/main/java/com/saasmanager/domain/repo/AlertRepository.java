package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.Alert;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {
  List<Alert> findAllByOrganization_IdAndReadFalseOrderByAlertDateAsc(Long orgId);
  Optional<Alert> findByIdAndOrganization_Id(Long id, Long orgId);
  boolean existsByOrganization_IdAndSubscription_IdAndAlertDateAndMessage(Long orgId, Long subscriptionId, LocalDate alertDate, String message);
}

