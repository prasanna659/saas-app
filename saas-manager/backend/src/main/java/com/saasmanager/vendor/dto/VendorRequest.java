package com.saasmanager.vendor.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record VendorRequest(
    @NotBlank String name,
    String website,
    String supportEmail,
    String contractUrl,
    String slaDetails,
    LocalDate contractEndDate
) {}

