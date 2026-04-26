package com.saasmanager.domain.model;

import com.saasmanager.domain.enums.AlertType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "alerts")
public class Alert {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "org_id", nullable = false)
  private Organization organization;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "subscription_id")
  private Subscription subscription;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AlertType type;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String message;

  @Column(name = "is_read", nullable = false)
  private boolean read = false;

  @Column(name = "alert_date", nullable = false)
  private LocalDate alertDate;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  public Long getId() { return id; }
  public Organization getOrganization() { return organization; }
  public void setOrganization(Organization organization) { this.organization = organization; }
  public Subscription getSubscription() { return subscription; }
  public void setSubscription(Subscription subscription) { this.subscription = subscription; }
  public AlertType getType() { return type; }
  public void setType(AlertType type) { this.type = type; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public boolean isRead() { return read; }
  public void setRead(boolean read) { this.read = read; }
  public LocalDate getAlertDate() { return alertDate; }
  public void setAlertDate(LocalDate alertDate) { this.alertDate = alertDate; }
  public Instant getCreatedAt() { return createdAt; }
}

