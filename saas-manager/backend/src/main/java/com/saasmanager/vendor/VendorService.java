package com.saasmanager.vendor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasmanager.domain.model.AuditLog;
import com.saasmanager.domain.model.Organization;
import com.saasmanager.domain.model.User;
import com.saasmanager.domain.model.Vendor;
import com.saasmanager.domain.repo.AuditLogRepository;
import com.saasmanager.domain.repo.OrganizationRepository;
import com.saasmanager.domain.repo.UserRepository;
import com.saasmanager.domain.repo.VendorRepository;
import com.saasmanager.security.CurrentUser;
import com.saasmanager.vendor.dto.VendorRequest;
import com.saasmanager.vendor.dto.VendorResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;

@Service
public class VendorService {
  private final VendorRepository vendorRepository;
  private final OrganizationRepository organizationRepository;
  private final UserRepository userRepository;
  private final AuditLogRepository auditLogRepository;
  private final ObjectMapper om = new ObjectMapper();

  public VendorService(
      VendorRepository vendorRepository,
      OrganizationRepository organizationRepository,
      UserRepository userRepository,
      AuditLogRepository auditLogRepository
  ) {
    this.vendorRepository = vendorRepository;
    this.organizationRepository = organizationRepository;
    this.userRepository = userRepository;
    this.auditLogRepository = auditLogRepository;
  }

  @Transactional(readOnly = true)
  public List<VendorResponse> list() {
    Long orgId = CurrentUser.require().orgId();
    return vendorRepository.findAllByOrganization_Id(orgId).stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public VendorResponse get(Long id) {
    Long orgId = CurrentUser.require().orgId();
    Vendor v = vendorRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Vendor not found"), null));
    return toResponse(v);
  }

  @Transactional
  public VendorResponse create(VendorRequest req) {
    var cu = CurrentUser.require();
    Organization org = organizationRepository.findById(cu.orgId()).orElseThrow();

    Vendor v = new Vendor();
    v.setOrganization(org);
    apply(req, v);
    vendorRepository.save(v);
    audit("CREATE", v.getId(), null, safeJson(toResponse(v)));
    return toResponse(v);
  }

  @Transactional
  public VendorResponse update(Long id, VendorRequest req) {
    Long orgId = CurrentUser.require().orgId();
    Vendor v = vendorRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Vendor not found"), null));
    String old = safeJson(toResponse(v));
    apply(req, v);
    vendorRepository.save(v);
    audit("UPDATE", v.getId(), old, safeJson(toResponse(v)));
    return toResponse(v);
  }

  @Transactional
  public void delete(Long id) {
    Long orgId = CurrentUser.require().orgId();
    Vendor v = vendorRepository.findByIdAndOrganization_Id(id, orgId)
        .orElseThrow(() -> new ErrorResponseException(HttpStatus.NOT_FOUND,
            org.springframework.http.ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Vendor not found"), null));
    audit("DELETE", v.getId(), safeJson(toResponse(v)), null);
    vendorRepository.delete(v);
  }

  private void apply(VendorRequest req, Vendor v) {
    v.setName(req.name().trim());
    v.setWebsite(req.website());
    v.setSupportEmail(req.supportEmail());
    v.setContractUrl(req.contractUrl());
    v.setSlaDetails(req.slaDetails());
    v.setContractEndDate(req.contractEndDate());
  }

  private VendorResponse toResponse(Vendor v) {
    return new VendorResponse(
        v.getId(),
        v.getOrganization().getId(),
        v.getName(),
        v.getWebsite(),
        v.getSupportEmail(),
        v.getContractUrl(),
        v.getSlaDetails(),
        v.getContractEndDate(),
        v.getCreatedAt()
    );
  }

  private void audit(String action, Object entityId, String oldValue, String newValue) {
    var cu = CurrentUser.require();
    AuditLog al = new AuditLog();
    al.setOrganization(organizationRepository.findById(cu.orgId()).orElseThrow());
    User user = userRepository.findById(cu.id()).orElse(null);
    al.setUser(user);
    al.setAction(action);
    al.setEntityType("Vendor");
    al.setEntityId(entityId == null ? null : String.valueOf(entityId));
    al.setOldValue(oldValue);
    al.setNewValue(newValue);
    auditLogRepository.save(al);
  }

  private String safeJson(Object o) {
    if (o == null) return null;
    try {
      return om.writeValueAsString(o);
    } catch (JsonProcessingException e) {
      return String.valueOf(o);
    }
  }
}

