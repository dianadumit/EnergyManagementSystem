package org.authms.repository;

import java.util.Optional;
import java.util.UUID;
import org.authms.entity.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredentialRepository extends JpaRepository<Credential, UUID> {
  Optional<Credential> findByUsername(String username);
  boolean existsByUsername(String username);
}
