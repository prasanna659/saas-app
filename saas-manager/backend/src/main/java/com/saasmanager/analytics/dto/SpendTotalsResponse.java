package com.saasmanager.analytics.dto;

import java.math.BigDecimal;

public record SpendTotalsResponse(
    BigDecimal monthlySpend,
    BigDecimal annualSpend,
    String currency
) {}

