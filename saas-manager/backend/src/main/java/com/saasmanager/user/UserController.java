package com.saasmanager.user;

import com.saasmanager.user.dto.AssignSubscriptionUserRequest;
import com.saasmanager.user.dto.InviteUserRequest;
import com.saasmanager.user.dto.UpdateRoleRequest;
import com.saasmanager.user.dto.UserResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserService service;

  public UserController(UserService service) {
    this.service = service;
  }

  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  public ResponseEntity<List<UserResponse>> list() {
    return ResponseEntity.ok(service.list());
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/invite")
  public ResponseEntity<UserResponse> invite(@Valid @RequestBody InviteUserRequest req) {
    return ResponseEntity.ok(service.invite(req));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PatchMapping("/{id}/role")
  public ResponseEntity<UserResponse> role(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest req) {
    return ResponseEntity.ok(service.updateRole(id, req.role()));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/assign-subscription")
  public ResponseEntity<Void> assign(@Valid @RequestBody AssignSubscriptionUserRequest req) {
    service.assignToSubscription(req.subscriptionId(), req.userId());
    return ResponseEntity.noContent().build();
  }

  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/assign-subscription")
  public ResponseEntity<Void> unassign(@Valid @RequestBody AssignSubscriptionUserRequest req) {
    service.unassignFromSubscription(req.subscriptionId(), req.userId());
    return ResponseEntity.noContent().build();
  }
}

