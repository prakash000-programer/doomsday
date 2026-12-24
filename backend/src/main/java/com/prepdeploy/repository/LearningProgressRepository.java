package com.prepdeploy.repository;

import com.prepdeploy.entity.LearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningProgressRepository extends JpaRepository<LearningProgress, Long> {
    List<LearningProgress> findByAssociateId(Long associateId);
    Optional<LearningProgress> findByAssociateIdAndResourceId(Long associateId, Long resourceId);
}