package com.saasmanager.ai.dto;

import jakarta.validation.constraints.NotNull;

public record AnomalyDetectRequest(@NotNull Long subscriptionId) {}

