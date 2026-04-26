package com.saasmanager.domain.model;

import com.saasmanager.domain.enums.AiSuggestionStatus;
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

@Entity
@Table(name = "ai_suggestions")
public class AiSuggestion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "org_id", nullable = false)
  private Organization organization;

  @Column(name = "suggestion_type", nullable = false)
  private String suggestionType;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String message;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "related_subscription_id")
  private Subscription relatedSubscription;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AiSuggestionStatus status = AiSuggestionStatus.PENDING;

  @Column(name = "estimated_savings")
  private String estimatedSavings;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  public Long getId() { return id; }
  public Organization getOrganization() { return organization; }
  public void setOrganization(Organization organization) { this.organization = organization; }
  public String getSuggestionType() { return suggestionType; }
  public void setSuggestionType(String suggestionType) { this.suggestionType = suggestionType; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public Subscription getRelatedSubscription() { return relatedSubscription; }
  public void setRelatedSubscription(Subscription relatedSubscription) { this.relatedSubscription = relatedSubscription; }
  public AiSuggestionStatus getStatus() { return status; }
  public void setStatus(AiSuggestionStatus status) { this.status = status; }
  public String getEstimatedSavings() { return estimatedSavings; }
  public void setEstimatedSavings(String estimatedSavings) { this.estimatedSavings = estimatedSavings; }
  public Instant getCreatedAt() { return createdAt; }
}

