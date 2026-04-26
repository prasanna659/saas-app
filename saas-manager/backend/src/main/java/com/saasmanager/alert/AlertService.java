package com.saasmanager.alert;

import com.saasmanager.domain.model.Alert;
import com.saasmanager.domain.model.Organization;
import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.repo.AlertRepository;
import com.saasmanager.domain.repo.OrganizationRepository;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.security.CurrentUser;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;

@Service
public class AlertService {
  private final AlertRepository alertRepository;
  private final SubscriptionRepository subscriptionRepository;
  private final OrganizationRepository organizationRepository;

  public AlertService(AlertRepository alertRepository, SubscriptionRepository subscriptionRepository, OrganizationRepository organizationRepository) {
    this.alertRepository = alertRepository;
    this.subscriptionRepository = subscriptionRepository;
    this.organizationRepository = organizationRepository;
  }

  @Transactional(readOnly = true)
  public List<Alert> unread() {
    Long orgId = CurrentUser.require().orgId();
    return alertRepository.findAllByOrganization_IdAndReadFalseOrderByAlertDateAsc(orgId);
  }

  @Transactional
  public void markRead(Long id) {
    Long orgId = CurrentUser.require().orgId();
    Alert a = alertRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Alert not found"), null));
    a.setRead(true);
    alertRepository.save(a);
  }

  @Transactional
  public Alert createRenewalAlert(Long orgId, Long subscriptionId, LocalDate alertDate, String message) {
    if (alertRepository.existsByOrganization_IdAndSubscription_IdAndAlertDateAndMessage(orgId, subscriptionId, alertDate, message)) {
      return null;
    }
    Organization org = organizationRepository.findById(orgId).orElseThrow();
    Subscription sub = subscriptionRepository.findByIdAndOrganization_Id(subscriptionId, orgId).orElseThrow();
    Alert a = new Alert();
    a.setOrganization(org);
    a.setSubscription(sub);
    a.setType(com.saasmanager.domain.enums.AlertType.RENEWAL);
    a.setMessage(message);
    a.setAlertDate(alertDate);
    return alertRepository.save(a);
  }
}

