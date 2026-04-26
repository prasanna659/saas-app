package com.saasmanager.user.dto;

import jakarta.validation.constraints.NotNull;

public record AssignSubscriptionUserRequest(
    @NotNull Long subscriptionId,
    @NotNull Long userId
) {}

