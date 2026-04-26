package com.saasmanager.vendor;

import com.saasmanager.vendor.dto.VendorRequest;
import com.saasmanager.vendor.dto.VendorResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {
  private final VendorService service;

  public VendorController(VendorService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<VendorResponse>> list() {
    return ResponseEntity.ok(service.list());
  }

  @GetMapping("/{id}")
  public ResponseEntity<VendorResponse> get(@PathVariable Long id) {
    return ResponseEntity.ok(service.get(id));
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @PostMapping
  public ResponseEntity<VendorResponse> create(@Valid @RequestBody VendorRequest req) {
    return ResponseEntity.ok(service.create(req));
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @PutMapping("/{id}")
  public ResponseEntity<VendorResponse> update(@PathVariable Long id, @Valid @RequestBody VendorRequest req) {
    return ResponseEntity.ok(service.update(id, req));
  }

  @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}

