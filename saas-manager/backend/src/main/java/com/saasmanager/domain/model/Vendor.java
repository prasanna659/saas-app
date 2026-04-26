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
import java.time.LocalDate;

@Entity
@Table(name = "vendors")
public class Vendor {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "org_id", nullable = false)
  private Organization organization;

  @Column(nullable = false)
  private String name;

  private String website;

  @Column(name = "support_email")
  private String supportEmail;

  @Column(name = "contract_url")
  private String contractUrl;

  @Column(name = "sla_details", columnDefinition = "TEXT")
  private String slaDetails;

  @Column(name = "contract_end_date")
  private LocalDate contractEndDate;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  public Long getId() { return id; }
  public Organization getOrganization() { return organization; }
  public void setOrganization(Organization organization) { this.organization = organization; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getWebsite() { return website; }
  public void setWebsite(String website) { this.website = website; }
  public String getSupportEmail() { return supportEmail; }
  public void setSupportEmail(String supportEmail) { this.supportEmail = supportEmail; }
  public String getContractUrl() { return contractUrl; }
  public void setContractUrl(String contractUrl) { this.contractUrl = contractUrl; }
  public String getSlaDetails() { return slaDetails; }
  public void setSlaDetails(String slaDetails) { this.slaDetails = slaDetails; }
  public LocalDate getContractEndDate() { return contractEndDate; }
  public void setContractEndDate(LocalDate contractEndDate) { this.contractEndDate = contractEndDate; }
  public Instant getCreatedAt() { return createdAt; }
}

