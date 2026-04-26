package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.Vendor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
  List<Vendor> findAllByOrganization_Id(Long orgId);
  Optional<Vendor> findByIdAndOrganization_Id(Long id, Long orgId);
}

