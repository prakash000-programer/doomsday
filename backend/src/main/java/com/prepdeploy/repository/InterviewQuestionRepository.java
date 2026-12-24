package com.prepdeploy.repository;

import com.prepdeploy.entity.InterviewQuestion;
import com.prepdeploy.entity.QuestionDifficulty;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    @Query("""
            SELECT DISTINCT q.technology
            FROM InterviewQuestion q
            WHERE q.active = true
            ORDER BY q.technology ASC
            """)
    List<String> findDistinctActiveTechnologies();

    @Query("""
            SELECT q
            FROM InterviewQuestion q
            WHERE q.active = true
              AND (:technology IS NULL OR LOWER(q.technology) = LOWER(:technology))
              AND (:topic IS NULL OR LOWER(q.topic) = LOWER(:topic))
              AND (:difficulty IS NULL OR q.difficulty = :difficulty)
            ORDER BY q.technology ASC, q.topic ASC, q.id ASC
            """)
    List<InterviewQuestion> findActiveByFilters(
            @Param("technology") String technology,
            @Param("topic") String topic,
            @Param("difficulty") QuestionDifficulty difficulty);
}
