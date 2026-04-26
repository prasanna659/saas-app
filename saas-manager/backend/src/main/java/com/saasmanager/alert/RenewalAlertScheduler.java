package com.saasmanager.alert;

import com.saasmanager.domain.enums.Role;
import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.domain.repo.UserRepository;
import com.saasmanager.notify.EmailService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RenewalAlertScheduler {
  private final SubscriptionRepository subscriptionRepository;
  private final UserRepository userRepository;
  private final AlertService alertService;
  private final EmailService emailService;

  public RenewalAlertScheduler(
      SubscriptionRepository subscriptionRepository,
      UserRepository userRepository,
      AlertService alertService,
      EmailService emailService
  ) {
    this.subscriptionRepository = subscriptionRepository;
    this.userRepository = userRepository;
    this.alertService = alertService;
    this.emailService = emailService;
  }

  // Daily at 02:05
  @Scheduled(cron = "0 5 2 * * *")
  public void runDaily() {
    LocalDate today = LocalDate.now();
    List<Integer> leadDays = List.of(30, 15, 7);

    // naive org scan; for MVP scale it's fine
    subscriptionRepository.findAll().stream()
        .filter(s -> s.getRenewalDate() != null)
        .forEach(s -> maybeAlert(today, leadDays, s));
  }

  private void maybeAlert(LocalDate today, List<Integer> leadDays, Subscription s) {
    LocalDate renewal = s.getRenewalDate();
    long daysTo = java.time.temporal.ChronoUnit.DAYS.between(today, renewal);
    if (!leadDays.contains((int) daysTo)) return;

    Long orgId = s.getOrganization().getId();
    String msg = "Renewal due in " + daysTo + " days: " + s.getToolName() + " (renewal " + renewal + ")";
    var alert = alertService.createRenewalAlert(orgId, s.getId(), today, msg);
    if (alert == null) return;

    List<String> emails = userRepository.findAllByOrganization_Id(orgId).stream()
        .filter(u -> u.getRole() == Role.ADMIN || u.getRole() == Role.MANAGER)
        .map(u -> u.getEmail())
        .toList();
    emailService.send(null, emails, "Subscription renewal reminder", msg);
  }
}

