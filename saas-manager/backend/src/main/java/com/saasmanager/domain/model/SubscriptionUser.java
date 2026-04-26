package com.saasmanager.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "subscription_users")
public class SubscriptionUser {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "subscription_id", nullable = false)
  private Subscription subscription;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(name = "assigned_at", nullable = false)
  private Instant assignedAt = Instant.now();

  @Column(name = "last_active")
  private Instant lastActive;

  public Long getId() { return id; }
  public Subscription getSubscription() { return subscription; }
  public void setSubscription(Subscription subscription) { this.subscription = subscription; }
  public User getUser() { return user; }
  public void setUser(User user) { this.user = user; }
  public Instant getAssignedAt() { return assignedAt; }
  public Instant getLastActive() { return lastActive; }
  public void setLastActive(Instant lastActive) { this.lastActive = lastActive; }
}

