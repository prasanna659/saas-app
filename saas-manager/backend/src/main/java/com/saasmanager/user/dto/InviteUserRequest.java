package com.saasmanager.user.dto;

import com.saasmanager.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteUserRequest(
    @NotBlank String name,
    @Email @NotBlank String email,
    @NotNull Role role
) {}

