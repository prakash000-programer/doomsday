package com.prepdeploy.repository;

import com.prepdeploy.entity.AssociateProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link AssociateProfile}.
 */
public interface AssociateProfileRepository extends JpaRepository<AssociateProfile, Long> {

    Optional<AssociateProfile> findByUserId(Long userId);

    Optional<AssociateProfile> findByEmailIgnoreCase(String email);

    boolean existsByUserId(Long userId);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<AssociateProfile> findBySelectedAccountId(Long selectedAccountId);
}
