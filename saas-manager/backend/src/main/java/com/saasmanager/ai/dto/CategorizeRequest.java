package com.saasmanager.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record CategorizeRequest(@NotBlank String toolName) {}

