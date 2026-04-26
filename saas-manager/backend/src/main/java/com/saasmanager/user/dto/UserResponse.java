package com.saasmanager.user.dto;

public record UserResponse(
    Long id,
    String name,
    String email,
    String role,
    Long orgId
) {}

