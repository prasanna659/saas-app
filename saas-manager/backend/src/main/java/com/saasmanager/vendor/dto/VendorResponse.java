package com.saasmanager.vendor.dto;

import java.time.Instant;
import java.time.LocalDate;

public record VendorResponse(
    Long id,
    Long orgId,
    String name,
    String website,
    String supportEmail,
    String contractUrl,
    String slaDetails,
    LocalDate contractEndDate,
    Instant createdAt
) {}

