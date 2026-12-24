package com.prepdeploy.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.prepdeploy.dto.AnswerRequest;
import com.prepdeploy.entity.AnswerOption;
import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.RecommendationCategory;
import com.prepdeploy.exception.InvalidRequestException;
import com.prepdeploy.service.AssessmentScoringService.ScoreSummary;
import com.prepdeploy.service.AssessmentScoringService.TopicScore;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AssessmentScoringServiceTest {

    private final AssessmentScoringService scoringService = new AssessmentScoringService();

    /** Every sample question has A as its correct answer. */
    private final List<AssessmentQuestion> questions = List.of(
            question(1, "Java", "OOP", 2),
            question(2, "Java", "OOP", 3),
            question(3, "Java", "Collections", 5));

    @Test
    @DisplayName("All answers correct gives full marks and no weak topics")
    void allCorrect() {
        ScoreSummary score = scoringService.score(questions, List.of(
                answer(1, AnswerOption.A), answer(2, AnswerOption.A), answer(3, AnswerOption.A)));

        assertThat(score.marksObtained()).isEqualTo(10);
        assertThat(score.totalMarks()).isEqualTo(10);
        assertThat(score.scorePercentage()).isEqualByComparingTo("100");
        assertThat(score.correctAnswers()).isEqualTo(3);
        assertThat(score.topicScores()).noneMatch(TopicScore::weakTopic);
    }

    @Test
    @DisplayName("All answers incorrect gives 0 and every topic is weak")
    void allIncorrect() {
        ScoreSummary score = scoringService.score(questions, List.of(
                answer(1, AnswerOption.B), answer(2, AnswerOption.C), answer(3, AnswerOption.D)));

        assertThat(score.marksObtained()).isZero();
        assertThat(score.scorePercentage()).isEqualByComparingTo("0");
        assertThat(score.answeredQuestions()).isEqualTo(3);
        assertThat(score.topicScores()).hasSize(2).allMatch(TopicScore::weakTopic);
    }

    @Test
    @DisplayName("An empty submission scores 0 out of the full total")
    void emptySubmission() {
        ScoreSummary score = scoringService.score(questions, List.of());

        assertThat(score.marksObtained()).isZero();
        assertThat(score.totalMarks()).isEqualTo(10);
        assertThat(score.scorePercentage()).isEqualByComparingTo("0");
        assertThat(score.answeredQuestions()).isZero();
    }

    @Test
    @DisplayName("Percentage is weighted by marks, not by number of questions")
    void weightedByMarks() {
        // 2 of 3 questions are right, but only 5 of 10 marks.
        ScoreSummary score = scoringService.score(questions, List.of(
                answer(1, AnswerOption.A), answer(2, AnswerOption.A), answer(3, AnswerOption.B)));

        assertThat(score.scorePercentage()).isEqualByComparingTo("50");
    }

    @Test
    @DisplayName("Marks are grouped by topic")
    void topicWiseScores() {
        ScoreSummary score = scoringService.score(questions, List.of(
                answer(1, AnswerOption.B), answer(2, AnswerOption.A), answer(3, AnswerOption.A)));

        TopicScore oop = topic(score, "OOP");
        assertThat(oop.technology()).isEqualTo("Java");
        assertThat(oop.marksObtained()).isEqualTo(3);
        assertThat(oop.totalMarks()).isEqualTo(5);
        assertThat(oop.scorePercentage()).isEqualByComparingTo("60");
        assertThat(oop.weakTopic()).isFalse();
        assertThat(topic(score, "Collections").scorePercentage()).isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("A topic with no submitted answers still appears, with 0%")
    void topicWithoutAnswers() {
        ScoreSummary score = scoringService.score(questions, List.of(
                answer(1, AnswerOption.A), answer(2, AnswerOption.A)));

        TopicScore collections = topic(score, "Collections");
        assertThat(collections.marksObtained()).isZero();
        assertThat(collections.totalMarks()).isEqualTo(5);
        assertThat(collections.weakTopic()).isTrue();
        assertThat(collections.recommendation()).isEqualTo(RecommendationCategory.TOPIC_REVISION);
    }

    @Test
    @DisplayName("The same topic name in two technologies is scored separately")
    void sameTopicInTwoTechnologies() {
        ScoreSummary score = scoringService.score(
                List.of(question(1, "Java", "Basics", 1), question(2, "SQL", "Basics", 1)),
                List.of(answer(1, AnswerOption.A)));

        assertThat(score.topicScores()).extracting(TopicScore::technology).containsExactly("Java", "SQL");
        assertThat(score.topicScores()).extracting(TopicScore::weakTopic).containsExactly(false, true);
    }

    @Test
    @DisplayName("Upper and lower case do not split a topic")
    void topicNamesIgnoreCase() {
        ScoreSummary score = scoringService.score(
                List.of(question(1, "Java", "OOP", 1), question(2, "java", "oop", 1)), List.of());

        assertThat(score.topicScores()).hasSize(1);
    }

    @Test
    @DisplayName("Weak topics match the example in the project brief")
    void weakTopicsFromBrief() {
        // 20 questions of 1 mark per topic, so each correct answer is worth 5%.
        List<AssessmentQuestion> bank = new ArrayList<>();
        List<AnswerRequest> answers = new ArrayList<>();
        addTopic(bank, answers, "OOP", 17);                // 85%
        addTopic(bank, answers, "Collections", 9);         // 45%
        addTopic(bank, answers, "Exception Handling", 11); // 55%
        addTopic(bank, answers, "Multithreading", 15);     // 75%

        ScoreSummary score = scoringService.score(bank, answers);

        assertThat(score.topicScores()).filteredOn(TopicScore::weakTopic)
                .extracting(TopicScore::topic)
                .containsExactly("Collections", "Exception Handling");
        assertThat(topic(score, "OOP").recommendation()).isEqualTo(RecommendationCategory.ADVANCED_EXERCISES);
        assertThat(topic(score, "Multithreading").recommendation())
                .isEqualTo(RecommendationCategory.PRACTICE_QUESTIONS);
    }

    @ParameterizedTest(name = "{0}% -> {1}")
    @CsvSource({
            "0,      TOPIC_REVISION",
            "59.99,  TOPIC_REVISION",
            "60,     PRACTICE_QUESTIONS",
            "75,     PRACTICE_QUESTIONS",
            "75.01,  ADVANCED_EXERCISES",
            "100,    ADVANCED_EXERCISES"
    })
    void recommendationThresholds(BigDecimal percentage, RecommendationCategory expected) {
        assertThat(scoringService.recommendFor(percentage)).isEqualTo(expected);
        assertThat(scoringService.isWeak(percentage)).isEqualTo(expected == RecommendationCategory.TOPIC_REVISION);
    }

    @Test
    @DisplayName("Zero total marks gives 0% instead of a division error")
    void zeroTotalMarks() {
        assertThat(scoringService.calculatePercentage(0, 0)).isEqualByComparingTo("0");
        assertThat(scoringService.score(List.of(), List.of()).scorePercentage()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Percentages are rounded to two decimals")
    void percentageRounding() {
        assertThat(scoringService.calculatePercentage(1, 3)).isEqualTo(new BigDecimal("33.33"));
        assertThat(scoringService.calculatePercentage(2, 3)).isEqualTo(new BigDecimal("66.67"));
    }

    @Test
    @DisplayName("A question id from outside the assessment is rejected")
    void invalidQuestionId() {
        assertThatThrownBy(() -> scoringService.score(questions, List.of(answer(99, AnswerOption.A))))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Answering the same question twice is rejected")
    void duplicateAnswers() {
        assertThatThrownBy(() -> scoringService.score(questions, List.of(
                answer(1, AnswerOption.A), answer(1, AnswerOption.B))))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("more than once");
    }

    private void addTopic(List<AssessmentQuestion> bank, List<AnswerRequest> answers, String topic, int correct) {
        for (int i = 0; i < 20; i++) {
            long id = bank.size() + 1L;
            bank.add(question(id, "Java", topic, 1));
            answers.add(answer(id, i < correct ? AnswerOption.A : AnswerOption.B));
        }
    }

    private static TopicScore topic(ScoreSummary score, String topic) {
        return score.topicScores().stream()
                .filter(topicScore -> topicScore.topic().equals(topic))
                .findFirst().orElseThrow();
    }

    private static AnswerRequest answer(long questionId, AnswerOption option) {
        return new AnswerRequest(questionId, option);
    }

    private static AssessmentQuestion question(long id, String technology, String topic, int marks) {
        AssessmentQuestion question = new AssessmentQuestion();
        question.setId(id);
        question.setTechnology(technology);
        question.setTopic(topic);
        question.setMarks(marks);
        question.setCorrectAnswer(AnswerOption.A);
        return question;
    }
}
