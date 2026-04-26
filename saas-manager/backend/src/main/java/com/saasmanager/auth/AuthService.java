package com.saasmanager.auth;

import com.saasmanager.auth.dto.AuthResponse;
import com.saasmanager.auth.dto.LoginRequest;
import com.saasmanager.auth.dto.RefreshRequest;
import com.saasmanager.auth.dto.RegisterRequest;
import com.saasmanager.config.AppProperties;
import com.saasmanager.domain.enums.Role;
import com.saasmanager.domain.model.Organization;
import com.saasmanager.domain.model.RefreshToken;
import com.saasmanager.domain.model.User;
import com.saasmanager.domain.repo.OrganizationRepository;
import com.saasmanager.domain.repo.RefreshTokenRepository;
import com.saasmanager.domain.repo.UserRepository;
import com.saasmanager.security.AuthUser;
import com.saasmanager.security.JwtService;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;
import org.springframework.http.HttpStatus;

@Service
public class AuthService {
  private final OrganizationRepository organizationRepository;
  private final UserRepository userRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final AppProperties props;
  private final SecureRandom rnd = new SecureRandom();

  public AuthService(
      OrganizationRepository organizationRepository,
      UserRepository userRepository,
      RefreshTokenRepository refreshTokenRepository,
      PasswordEncoder passwordEncoder,
      AuthenticationManager authenticationManager,
      JwtService jwtService,
      AppProperties props
  ) {
    this.organizationRepository = organizationRepository;
    this.userRepository = userRepository;
    this.refreshTokenRepository = refreshTokenRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
    this.props = props;
  }

  @Transactional
  public AuthResponse register(RegisterRequest req) {
    String email = req.email().toLowerCase().trim();
    if (userRepository.findByEmail(email).isPresent()) {
      throw new ErrorResponseException(HttpStatus.CONFLICT, org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email already registered"), null);
    }
    if (organizationRepository.findByDomain(req.orgDomain().toLowerCase().trim()).isPresent()) {
      throw new ErrorResponseException(HttpStatus.CONFLICT, org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Organization domain already exists"), null);
    }

    Organization org = new Organization();
    org.setName(req.orgName().trim());
    org.setDomain(req.orgDomain().toLowerCase().trim());
    org.setPlan(req.orgPlan().trim());
    organizationRepository.save(org);

    User user = new User();
    user.setName(req.name().trim());
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(req.password()));
    user.setRole(Role.ADMIN);
    user.setOrganization(org);
    userRepository.save(user);

    return issueTokens(user);
  }

  @Transactional
  public AuthResponse login(LoginRequest req) {
    String email = req.email().toLowerCase().trim();
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password()));
    User user = userRepository.findByEmail(email).orElseThrow(() -> new ErrorResponseException(HttpStatus.UNAUTHORIZED,
        org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid credentials"), null));
    return issueTokens(user);
  }

  @Transactional
  public AuthResponse refresh(RefreshRequest req) {
    RefreshToken rt = refreshTokenRepository.findByToken(req.refreshToken().trim())
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.UNAUTHORIZED,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid refresh token"), null));
    if (!rt.isActive()) {
      throw new ErrorResponseException(HttpStatus.UNAUTHORIZED,
          org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Refresh token expired or revoked"), null);
    }

    User user = rt.getUser();
    // rotate
    rt.setRevokedAt(Instant.now());
    refreshTokenRepository.save(rt);

    return issueTokens(user);
  }

  @Transactional
  public void logout(String refreshToken) {
    refreshTokenRepository.findByToken(refreshToken.trim()).ifPresent(rt -> {
      rt.setRevokedAt(Instant.now());
      refreshTokenRepository.save(rt);
    });
  }

  private AuthResponse issueTokens(User user) {
    AuthUser au = new AuthUser(user);
    String access = jwtService.createAccessToken(au);

    RefreshToken rt = new RefreshToken();
    rt.setUser(user);
    rt.setToken(newRefreshToken());
    rt.setExpiresAt(Instant.now().plus(props.getSecurity().getJwt().getRefreshTokenTtlDays(), ChronoUnit.DAYS));
    refreshTokenRepository.save(rt);

    return new AuthResponse(
        access,
        rt.getToken(),
        new AuthResponse.UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole().name(), user.getOrganization().getId())
    );
  }

  private String newRefreshToken() {
    byte[] bytes = new byte[48];
    rnd.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }
}

