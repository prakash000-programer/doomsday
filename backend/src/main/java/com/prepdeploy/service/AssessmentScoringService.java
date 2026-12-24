package com.prepdeploy.service;

import com.prepdeploy.dto.AnswerRequest;
import com.prepdeploy.entity.AnswerOption;
import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.RecommendationCategory;
import com.prepdeploy.exception.InvalidRequestException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Pure scoring rules: no database and no HTTP, so every rule can be unit tested directly.
 */
@Service
public class AssessmentScoringService {

    /** Below this percentage a topic is weak. */
    static final BigDecimal WEAK_TOPIC_THRESHOLD = new BigDecimal("60");
    /** Up to and including this percentage, practice questions are recommended. */
    static final BigDecimal PRACTICE_UPPER_LIMIT = new BigDecimal("75");

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    /** Score of one topic. */
    public record TopicScore(String technology, String topic, int marksObtained, int totalMarks,
                             BigDecimal scorePercentage, boolean weakTopic,
                             RecommendationCategory recommendation) {
    }

    /** Score of the whole submission. */
    public record ScoreSummary(int marksObtained, int totalMarks, BigDecimal scorePercentage,
                               int totalQuestions, int answeredQuestions, int correctAnswers,
                               List<TopicScore> topicScores) {
    }

    /**
     * Scores a submission against ALL questions of the assessment. A question without an answer
     * earns 0 marks but still counts in the totals, so skipping hard questions never helps.
     *
     * @throws InvalidRequestException if a question id is unknown or answered twice
     */
    public ScoreSummary score(List<AssessmentQuestion> questions, List<AnswerRequest> answers) {
        Map<Long, AnswerOption> selectedAnswers = validateAnswers(questions, answers);

        int marksObtained = 0;
        int totalMarks = 0;
        int correctAnswers = 0;
        // LinkedHashMap keeps topics in the order in which the questions appear.
        Map<String, TopicMarks> marksByTopic = new LinkedHashMap<>();

        for (AssessmentQuestion question : questions) {
            boolean correct = question.getCorrectAnswer() == selectedAnswers.get(question.getId());
            int earned = correct ? question.getMarks() : 0;

            marksObtained += earned;
            totalMarks += question.getMarks();
            if (correct) {
                correctAnswers++;
            }
            marksByTopic.computeIfAbsent(topicKey(question.getTechnology(), question.getTopic()),
                            key -> new TopicMarks(question.getTechnology(), question.getTopic()))
                    .add(earned, question.getMarks());
        }

        List<TopicScore> topicScores = new ArrayList<>();
        for (TopicMarks topic : marksByTopic.values()) {
            topicScores.add(toTopicScore(topic));
        }

        return new ScoreSummary(marksObtained, totalMarks, calculatePercentage(marksObtained, totalMarks),
                questions.size(), selectedAnswers.size(), correctAnswers, topicScores);
    }

    /**
     * scorePercentage = (marksObtained / totalMarks) * 100, rounded to 2 decimals.
     * Returns 0 when totalMarks is 0 instead of dividing by zero.
     */
    public BigDecimal calculatePercentage(int marksObtained, int totalMarks) {
        if (totalMarks == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        // Multiply first: dividing first would round twice and lose accuracy.
        return BigDecimal.valueOf(marksObtained)
                .multiply(ONE_HUNDRED)
                .divide(BigDecimal.valueOf(totalMarks), 2, RoundingMode.HALF_UP);
    }

    /** Below 60: revision. 60 to 75 inclusive: practice. Above 75: advanced exercises. */
    public RecommendationCategory recommendFor(BigDecimal scorePercentage) {
        if (isWeak(scorePercentage)) {
            return RecommendationCategory.TOPIC_REVISION;
        }
        if (scorePercentage.compareTo(PRACTICE_UPPER_LIMIT) <= 0) {
            return RecommendationCategory.PRACTICE_QUESTIONS;
        }
        return RecommendationCategory.ADVANCED_EXERCISES;
    }

    public boolean isWeak(BigDecimal scorePercentage) {
        return scorePercentage.compareTo(WEAK_TOPIC_THRESHOLD) < 0;
    }

    /** Same key for "Java" and " java", so spelling differences do not split a topic. */
    static String topicKey(String technology, String topic) {
        return normalize(technology) + "|" + normalize(topic);
    }

    static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private Map<Long, AnswerOption> validateAnswers(List<AssessmentQuestion> questions,
                                                    List<AnswerRequest> answers) {
        Set<Long> validIds = questions.stream().map(AssessmentQuestion::getId).collect(Collectors.toSet());
        Map<Long, AnswerOption> selectedAnswers = new HashMap<>();
        for (AnswerRequest answer : answers) {
            if (!validIds.contains(answer.questionId())) {
                throw new InvalidRequestException(
                        "Question " + answer.questionId() + " does not belong to this assessment");
            }
            if (selectedAnswers.putIfAbsent(answer.questionId(), answer.selectedAnswer()) != null) {
                throw new InvalidRequestException(
                        "Question " + answer.questionId() + " was answered more than once");
            }
        }
        return selectedAnswers;
    }

    private TopicScore toTopicScore(TopicMarks topic) {
        BigDecimal percentage = calculatePercentage(topic.marksObtained, topic.totalMarks);
        return new TopicScore(topic.technology, topic.topic, topic.marksObtained, topic.totalMarks,
                percentage, isWeak(percentage), recommendFor(percentage));
    }

    /** Running total for one topic while the questions are being scored. */
    private static final class TopicMarks {
        private final String technology;
        private final String topic;
        private int marksObtained;
        private int totalMarks;

        private TopicMarks(String technology, String topic) {
            this.technology = technology;
            this.topic = topic;
        }

        private void add(int earned, int possible) {
            marksObtained += earned;
            totalMarks += possible;
        }
    }
}
