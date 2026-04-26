package com.saasmanager.domain.repo;

import com.saasmanager.domain.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);
  List<User> findAllByOrganization_Id(Long orgId);
}

