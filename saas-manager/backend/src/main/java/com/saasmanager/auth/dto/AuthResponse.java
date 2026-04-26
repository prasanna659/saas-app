package com.saasmanager.auth.dto;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    UserInfo user
) {
  public record UserInfo(Long id, String name, String email, String role, Long orgId) {}
}

