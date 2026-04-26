package com.saasmanager.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
  private final Security security = new Security();
  private final Cors cors = new Cors();
  private final Anthropic anthropic = new Anthropic();

  public Security getSecurity() { return security; }
  public Cors getCors() { return cors; }
  public Anthropic getAnthropic() { return anthropic; }

  public static class Security {
    private final Jwt jwt = new Jwt();
    public Jwt getJwt() { return jwt; }
    public static class Jwt {
      private String issuer;
      private long accessTokenTtlMinutes;
      private long refreshTokenTtlDays;
      private String secret;
      public String getIssuer() { return issuer; }
      public void setIssuer(String issuer) { this.issuer = issuer; }
      public long getAccessTokenTtlMinutes() { return accessTokenTtlMinutes; }
      public void setAccessTokenTtlMinutes(long accessTokenTtlMinutes) { this.accessTokenTtlMinutes = accessTokenTtlMinutes; }
      public long getRefreshTokenTtlDays() { return refreshTokenTtlDays; }
      public void setRefreshTokenTtlDays(long refreshTokenTtlDays) { this.refreshTokenTtlDays = refreshTokenTtlDays; }
      public String getSecret() { return secret; }
      public void setSecret(String secret) { this.secret = secret; }
    }
  }

  public static class Cors {
    private List<String> allowedOrigins = List.of("http://localhost:3000");
    public List<String> getAllowedOrigins() { return allowedOrigins; }
    public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
  }

  public static class Anthropic {
    private String apiKey;
    private String model;
    private String baseUrl;
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
  }
}

