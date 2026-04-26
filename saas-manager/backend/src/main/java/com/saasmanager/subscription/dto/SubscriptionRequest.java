package com.saasmanager.subscription.dto;

import com.saasmanager.domain.enums.BillingCycle;
import com.saasmanager.domain.enums.SubscriptionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionRequest(
    @NotBlank String toolName,
    Long vendorId,
    @NotBlank String category,
    @NotNull SubscriptionStatus status,
    @NotNull BillingCycle billingCycle,
    @NotNull @DecimalMin("0.0") BigDecimal cost,
    @NotBlank String currency,
    @NotNull @Min(0) Integer seatsTotal,
    @NotNull @Min(0) Integer seatsUsed,
    LocalDate startDate,
    LocalDate renewalDate,
    String notes,
    String department
) {}

