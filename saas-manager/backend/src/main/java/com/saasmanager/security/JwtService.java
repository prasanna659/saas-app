package com.saasmanager.security;

import com.saasmanager.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final AppProperties props;
  private final SecretKey key;

  public JwtService(AppProperties props) {
    this.props = props;
    this.key = Keys.hmacShaKeyFor(props.getSecurity().getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
  }

  public String createAccessToken(AuthUser user) {
    Instant now = Instant.now();
    Instant exp = now.plus(props.getSecurity().getJwt().getAccessTokenTtlMinutes(), ChronoUnit.MINUTES);
    return Jwts.builder()
        .issuer(props.getSecurity().getJwt().getIssuer())
        .subject(user.getUsername())
        .issuedAt(Date.from(now))
        .expiration(Date.from(exp))
        .claim("uid", user.id())
        .claim("org", user.orgId())
        .claim("role", user.role().name())
        .signWith(key)
        .compact();
  }

  public Claims parse(String jwt) {
    return Jwts.parser().verifyWith(key).build().parseSignedClaims(jwt).getPayload();
  }
}

