package com.prepdeploy.repository;

import com.prepdeploy.entity.AssociateSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link AssociateSkill}.
 */
public interface AssociateSkillRepository extends JpaRepository<AssociateSkill, Long> {

    List<AssociateSkill> findByAssociateProfileIdOrderBySkillNameAsc(Long associateId);

    Optional<AssociateSkill> findByIdAndAssociateProfileId(Long skillId, Long associateId);

    boolean existsByAssociateProfileIdAndSkillNameIgnoreCase(Long associateId, String skillName);

    boolean existsByAssociateProfileIdAndSkillNameIgnoreCaseAndIdNot(
        Long associateId,
        String skillName,
        Long excludedSkillId
    );
}
