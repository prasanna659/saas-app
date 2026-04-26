package com.saasmanager.user.dto;

import com.saasmanager.domain.enums.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(@NotNull Role role) {}

