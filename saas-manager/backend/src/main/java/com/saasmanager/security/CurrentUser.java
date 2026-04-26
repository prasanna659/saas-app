package com.saasmanager.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
  private CurrentUser() {}

  public static AuthUser require() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth.getPrincipal() == null || !(auth.getPrincipal() instanceof AuthUser au)) {
      throw new IllegalStateException("Not authenticated");
    }
    return au;
  }
}

