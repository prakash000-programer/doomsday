package com.prepdeploy.entity;

/** What an associate should do next for a topic. Member 4 maps these to learning resources. */
public enum RecommendationCategory {
    /** Below 60%. */
    TOPIC_REVISION,
    /** 60% to 75%, both included. */
    PRACTICE_QUESTIONS,
    /** Above 75%. */
    ADVANCED_EXERCISES
}
