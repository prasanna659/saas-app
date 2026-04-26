package com.saasmanager.analytics.dto;

public record SavingsOpportunity(
    Long subscriptionId,
    String toolName,
    String reason,
    Integer utilizationPercent
) {}

