package com.prepdeploy.repository;

import com.prepdeploy.entity.AssessmentQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssessmentQuestionRepository
        extends JpaRepository<AssessmentQuestion, Long>, JpaSpecificationExecutor<AssessmentQuestion> {

    List<AssessmentQuestion> findByAssessmentIdOrderById(Long assessmentId);
}
