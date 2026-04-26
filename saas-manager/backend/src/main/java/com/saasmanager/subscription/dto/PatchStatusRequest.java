package com.saasmanager.subscription.dto;

import com.saasmanager.domain.enums.SubscriptionStatus;
import jakarta.validation.constraints.NotNull;

public record PatchStatusRequest(@NotNull SubscriptionStatus status) {}

