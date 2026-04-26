package com.saasmanager.domain.model;

import com.saasmanager.domain.enums.BillingCycle;
import com.saasmanager.domain.enums.SubscriptionStatus;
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
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
public class Subscription {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "org_id", nullable = false)
  private Organization organization;

  @Column(name = "tool_name", nullable = false)
  private String toolName;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "vendor_id")
  private Vendor vendor;

  @Column(nullable = false)
  private String category;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

  @Enumerated(EnumType.STRING)
  @Column(name = "billing_cycle", nullable = false)
  private BillingCycle billingCycle = BillingCycle.MONTHLY;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal cost = BigDecimal.ZERO;

  @Column(nullable = false, length = 3)
  private String currency = "USD";

  @Column(name = "seats_total", nullable = false)
  private Integer seatsTotal = 0;

  @Column(name = "seats_used", nullable = false)
  private Integer seatsUsed = 0;

  @Column(name = "start_date")
  private LocalDate startDate;

  @Column(name = "renewal_date")
  private LocalDate renewalDate;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @Column
  private String department;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "created_by")
  private User createdBy;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt = Instant.now();

  public Long getId() { return id; }
  public Organization getOrganization() { return organization; }
  public void setOrganization(Organization organization) { this.organization = organization; }
  public String getToolName() { return toolName; }
  public void setToolName(String toolName) { this.toolName = toolName; }
  public Vendor getVendor() { return vendor; }
  public void setVendor(Vendor vendor) { this.vendor = vendor; }
  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }
  public SubscriptionStatus getStatus() { return status; }
  public void setStatus(SubscriptionStatus status) { this.status = status; }
  public BillingCycle getBillingCycle() { return billingCycle; }
  public void setBillingCycle(BillingCycle billingCycle) { this.billingCycle = billingCycle; }
  public BigDecimal getCost() { return cost; }
  public void setCost(BigDecimal cost) { this.cost = cost; }
  public String getCurrency() { return currency; }
  public void setCurrency(String currency) { this.currency = currency; }
  public Integer getSeatsTotal() { return seatsTotal; }
  public void setSeatsTotal(Integer seatsTotal) { this.seatsTotal = seatsTotal; }
  public Integer getSeatsUsed() { return seatsUsed; }
  public void setSeatsUsed(Integer seatsUsed) { this.seatsUsed = seatsUsed; }
  public LocalDate getStartDate() { return startDate; }
  public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
  public LocalDate getRenewalDate() { return renewalDate; }
  public void setRenewalDate(LocalDate renewalDate) { this.renewalDate = renewalDate; }
  public String getNotes() { return notes; }
  public void setNotes(String notes) { this.notes = notes; }
  public String getDepartment() { return department; }
  public void setDepartment(String department) { this.department = department; }
  public User getCreatedBy() { return createdBy; }
  public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
  public void touchUpdatedAt() { this.updatedAt = Instant.now(); }

  public int utilizationPercent() {
    if (seatsTotal == null || seatsTotal <= 0 || seatsUsed == null || seatsUsed < 0) return 0;
    return (int) Math.round((seatsUsed.doubleValue() / seatsTotal.doubleValue()) * 100.0);
  }
}

