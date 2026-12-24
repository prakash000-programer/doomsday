package com.prepdeploy.repository;

import com.prepdeploy.entity.AssessmentResult;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {

    /** Loads the assessment and topic rows in the same query to avoid extra round trips. */
    @Query("""
            select r from AssessmentResult r
            join fetch r.assessment
            left join fetch r.topicResults
            where r.id = :resultId
            """)
    Optional<AssessmentResult> findWithTopicsById(@Param("resultId") Long resultId);

    /** Every attempt of one associate, newest first. */
    @Query("""
            select r from AssessmentResult r
            join fetch r.assessment
            left join fetch r.topicResults
            where r.associateId = :associateId
            order by r.submittedAt desc, r.id desc
            """)
    List<AssessmentResult> findAllWithTopicsByAssociateId(@Param("associateId") Long associateId);
}
