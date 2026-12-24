package com.prepdeploy.repository;

import com.prepdeploy.entity.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {
    List<LearningResource> findByTechnologyIgnoreCase(String technology);
    List<LearningResource> findByTechnologyIgnoreCaseAndTopicIgnoreCase(String technology, String topic);
    List<LearningResource> findByTechnologyInIgnoreCase(List<String> technologies);
    List<LearningResource> findByTitleContainingIgnoreCaseOrTopicContainingIgnoreCaseOrTechnologyContainingIgnoreCase(
            String title, String topic, String technology);
}