package com.saasmanager.analytics.dto;

import java.math.BigDecimal;

public record RoiRow(
    Long subscriptionId,
    String toolName,
    Integer seatsTotal,
    Integer seatsUsed,
    Integer utilizationPercent,
    BigDecimal cost,
    String currency,
    BigDecimal costPerUsedSeat
) {}

