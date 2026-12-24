package com.prepdeploy.repository;

import com.prepdeploy.entity.InterviewStatus;
import com.prepdeploy.entity.MockInterview;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MockInterviewRepository extends JpaRepository<MockInterview, Long> {

    List<MockInterview> findByAssociateIdOrderByStartedAtDesc(Long associateId);

    List<MockInterview> findByTrainerIdAndStatusOrderBySubmittedAtAsc(Long trainerId, InterviewStatus status);

    List<MockInterview> findByAssociateIdAndStatusOrderByEvaluatedAtDesc(Long associateId, InterviewStatus status);

    @Query("""
            SELECT m
            FROM MockInterview m
            WHERE m.trainerId = :trainerId
              AND m.status <> com.prepdeploy.entity.InterviewStatus.IN_PROGRESS
              AND (:status IS NULL OR m.status = :status)
              AND (:technology IS NULL OR LOWER(m.technology) = LOWER(:technology))
            ORDER BY m.submittedAt DESC, m.id DESC
            """)
    List<MockInterview> findAssignedForTrainer(
            @Param("trainerId") Long trainerId,
            @Param("status") InterviewStatus status,
            @Param("technology") String technology);

    long countByTrainerIdAndStatus(Long trainerId, InterviewStatus status);
}
