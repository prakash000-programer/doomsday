package com.prepdeploy.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_resources")
public class LearningResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String technology;   // Java, Spring Boot, SQL...
    private String topic;        // OOP, Collections, Joins...
    private String resourceType; // NOTES, TUTORIAL, VIDEO, ARTICLE, PRACTICE
    private String difficultyLevel; // Beginner, Intermediate, Advanced
    private Integer estimatedMinutes;

    @Column(length = 2000)
    private String description;

    @Column(length = 5000)
    private String content; // revision notes

    private String url; // tutorial link
    private LocalDateTime createdAt = LocalDateTime.now();

    public LearningResource() {}

    public LearningResource(String title, String technology, String topic,
                            String resourceType, String difficultyLevel,
                            Integer estimatedMinutes, String description,
                            String content, String url) {
        this.title = title;
        this.technology = technology;
        this.topic = topic;
        this.resourceType = resourceType;
        this.difficultyLevel = difficultyLevel;
        this.estimatedMinutes = estimatedMinutes;
        this.description = description;
        this.content = content;
        this.url = url;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTechnology() { return technology; }
    public void setTechnology(String technology) { this.technology = technology; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }
    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}