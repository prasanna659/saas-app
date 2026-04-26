package com.saasmanager.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
    @NotBlank String orgName,
    @NotBlank String orgDomain,
    @NotBlank String orgPlan,
    @NotBlank String name,
    @Email @NotBlank String email,
    @NotBlank String password
) {}

