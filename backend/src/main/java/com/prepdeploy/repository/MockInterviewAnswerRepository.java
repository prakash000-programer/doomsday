package com.prepdeploy.repository;

import com.prepdeploy.entity.MockInterviewAnswer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MockInterviewAnswerRepository extends JpaRepository<MockInterviewAnswer, Long> {

    List<MockInterviewAnswer> findByMockInterviewIdOrderByIdAsc(Long mockInterviewId);
}
