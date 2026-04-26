package com.saasmanager.subscription;

import com.saasmanager.subscription.dto.PatchStatusRequest;
import com.saasmanager.subscription.dto.SubscriptionRequest;
import com.saasmanager.subscription.dto.SubscriptionResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
  private final SubscriptionService service;

  public SubscriptionController(SubscriptionService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<SubscriptionResponse>> list() {
    return ResponseEntity.ok(service.list());
  }

  @GetMapping("/{id}")
  public ResponseEntity<SubscriptionResponse> get(@PathVariable Long id) {
    return ResponseEntity.ok(service.get(id));
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @PostMapping
  public ResponseEntity<SubscriptionResponse> create(@Valid @RequestBody SubscriptionRequest req) {
    return ResponseEntity.ok(service.create(req));
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @PutMapping("/{id}")
  public ResponseEntity<SubscriptionResponse> update(@PathVariable Long id, @Valid @RequestBody SubscriptionRequest req) {
    return ResponseEntity.ok(service.update(id, req));
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @PatchMapping("/{id}/status")
  public ResponseEntity<SubscriptionResponse> patchStatus(@PathVariable Long id, @Valid @RequestBody PatchStatusRequest req) {
    return ResponseEntity.ok(service.patchStatus(id, req.status()));
  }

  @GetMapping("/expiring-soon")
  public ResponseEntity<List<SubscriptionResponse>> expiringSoon(@RequestParam(defaultValue = "30") int days) {
    return ResponseEntity.ok(service.expiringSoon(days));
  }

  @GetMapping("/by-category")
  public ResponseEntity<Map<String, Long>> byCategory() {
    return ResponseEntity.ok(service.byCategoryCounts());
  }

  @GetMapping("/underutilized")
  public ResponseEntity<List<SubscriptionResponse>> underutilized() {
    return ResponseEntity.ok(service.underutilized());
  }
}

