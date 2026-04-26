package com.saasmanager.audit;

import com.saasmanager.domain.repo.AuditLogRepository;
import com.saasmanager.security.CurrentUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {
  private final AuditLogRepository repo;

  public AuditLogController(AuditLogRepository repo) {
    this.repo = repo;
  }

  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  public ResponseEntity<Page<?>> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size
  ) {
    Long orgId = CurrentUser.require().orgId();
    Pageable p = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
    return ResponseEntity.ok(repo.findAllByOrganization_IdOrderByTimestampDesc(orgId, p));
  }
}

