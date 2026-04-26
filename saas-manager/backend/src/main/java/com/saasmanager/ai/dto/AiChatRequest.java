package com.saasmanager.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record AiChatRequest(@NotBlank String message) {}

