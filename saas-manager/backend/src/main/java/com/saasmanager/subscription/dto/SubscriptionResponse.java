package com.saasmanager.subscription.dto;

import com.saasmanager.domain.enums.BillingCycle;
import com.saasmanager.domain.enums.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record SubscriptionResponse(
    Long id,
    Long orgId,
    String toolName,
    Long vendorId,
    String vendorName,
    String category,
    SubscriptionStatus status,
    BillingCycle billingCycle,
    BigDecimal cost,
    String currency,
    Integer seatsTotal,
    Integer seatsUsed,
    Integer utilizationPercent,
    LocalDate startDate,
    LocalDate renewalDate,
    String notes,
    String department,
    Instant createdAt,
    Instant updatedAt
) {}

