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
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "spend_history")
public class SpendHistory {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "subscription_id", nullable = false)
  private Subscription subscription;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(nullable = false, length = 3)
  private String currency;

  @Column(name = "billing_date", nullable = false)
  private LocalDate billingDate;

  @Column(name = "invoice_url")
  private String invoiceUrl;

  public Long getId() { return id; }
  public Subscription getSubscription() { return subscription; }
  public void setSubscription(Subscription subscription) { this.subscription = subscription; }
  public BigDecimal getAmount() { return amount; }
  public void setAmount(BigDecimal amount) { this.amount = amount; }
  public String getCurrency() { return currency; }
  public void setCurrency(String currency) { this.currency = currency; }
  public LocalDate getBillingDate() { return billingDate; }
  public void setBillingDate(LocalDate billingDate) { this.billingDate = billingDate; }
  public String getInvoiceUrl() { return invoiceUrl; }
  public void setInvoiceUrl(String invoiceUrl) { this.invoiceUrl = invoiceUrl; }
}

