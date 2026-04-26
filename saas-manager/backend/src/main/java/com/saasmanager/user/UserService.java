package com.saasmanager.user;

import com.saasmanager.domain.model.Organization;
import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.model.SubscriptionUser;
import com.saasmanager.domain.model.User;
import com.saasmanager.domain.repo.OrganizationRepository;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.domain.repo.SubscriptionUserRepository;
import com.saasmanager.domain.repo.UserRepository;
import com.saasmanager.notify.EmailService;
import com.saasmanager.security.CurrentUser;
import com.saasmanager.user.dto.InviteUserRequest;
import com.saasmanager.user.dto.UserResponse;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final OrganizationRepository organizationRepository;
  private final SubscriptionRepository subscriptionRepository;
  private final SubscriptionUserRepository subscriptionUserRepository;
  private final PasswordEncoder passwordEncoder;
  private final EmailService emailService;
  private final SecureRandom rnd = new SecureRandom();

  public UserService(
      UserRepository userRepository,
      OrganizationRepository organizationRepository,
      SubscriptionRepository subscriptionRepository,
      SubscriptionUserRepository subscriptionUserRepository,
      PasswordEncoder passwordEncoder,
      EmailService emailService
  ) {
    this.userRepository = userRepository;
    this.organizationRepository = organizationRepository;
    this.subscriptionRepository = subscriptionRepository;
    this.subscriptionUserRepository = subscriptionUserRepository;
    this.passwordEncoder = passwordEncoder;
    this.emailService = emailService;
  }

  @Transactional(readOnly = true)
  public List<UserResponse> list() {
    Long orgId = CurrentUser.require().orgId();
    return userRepository.findAllByOrganization_Id(orgId).stream().map(this::toResponse).toList();
  }

  @Transactional
  public UserResponse invite(InviteUserRequest req) {
    var cu = CurrentUser.require();
    Long orgId = cu.orgId();
    String email = req.email().toLowerCase().trim();
    if (userRepository.findByEmail(email).isPresent()) {
      throw new ErrorResponseException(HttpStatus.CONFLICT,
          org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email already exists"), null);
    }

    Organization org = organizationRepository.findById(orgId).orElseThrow();
    String tempPassword = tempPassword();

    User u = new User();
    u.setOrganization(org);
    u.setName(req.name().trim());
    u.setEmail(email);
    u.setRole(req.role());
    u.setPasswordHash(passwordEncoder.encode(tempPassword));
    userRepository.save(u);

    emailService.send(null, List.of(email), "You were invited to SaaS Manager",
        "You have been invited to SaaS Manager.\n\nTemporary password: " + tempPassword + "\n\nPlease login and change it.");
    return toResponse(u);
  }

  @Transactional
  public UserResponse updateRole(Long userId, com.saasmanager.domain.enums.Role role) {
    Long orgId = CurrentUser.require().orgId();
    User u = userRepository.findById(userId).orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
        org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "User not found"), null));
    if (!u.getOrganization().getId().equals(orgId)) {
      throw new ErrorResponseException(HttpStatus.NOT_FOUND,
          org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "User not found"), null);
    }
    u.setRole(role);
    userRepository.save(u);
    return toResponse(u);
  }

  @Transactional
  public void assignToSubscription(Long subscriptionId, Long userId) {
    Long orgId = CurrentUser.require().orgId();
    Subscription sub = subscriptionRepository.findByIdAndOrganization_Id(subscriptionId, orgId).orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
        org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    User u = userRepository.findById(userId).orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
        org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "User not found"), null));
    if (!u.getOrganization().getId().equals(orgId)) {
      throw new ErrorResponseException(HttpStatus.BAD_REQUEST,
          org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "User not in org"), null);
    }
    SubscriptionUser su = new SubscriptionUser();
    su.setSubscription(sub);
    su.setUser(u);
    subscriptionUserRepository.save(su);
  }

  @Transactional
  public void unassignFromSubscription(Long subscriptionId, Long userId) {
    Long orgId = CurrentUser.require().orgId();
    subscriptionRepository.findByIdAndOrganization_Id(subscriptionId, orgId).orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
        org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Subscription not found"), null));
    subscriptionUserRepository.deleteAllBySubscription_IdAndUser_Id(subscriptionId, userId);
  }

  private UserResponse toResponse(User u) {
    return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole().name(), u.getOrganization().getId());
  }

  private String tempPassword() {
    byte[] b = new byte[9];
    rnd.nextBytes(b);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
  }
}

