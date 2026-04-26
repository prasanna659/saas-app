package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
  Page<AuditLog> findAllByOrganization_IdOrderByTimestampDesc(Long orgId, Pageable pageable);
}

