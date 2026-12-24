package com.prepdeploy.repository;

import com.prepdeploy.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    boolean existsByTitleIgnoreCase(String title);
}
