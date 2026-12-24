package com.prepdeploy.dto;

import com.prepdeploy.entity.AssessmentQuestion;
import com.prepdeploy.entity.DifficultyLevel;

/**
 * Public view of a question. The correct answer is left out on purpose:
 * do not add it here, because associates can read every response in the browser.
 */
public record QuestionResponse(
        Long questionId,
        Long assessmentId,
        String questionText,
        String technology,
        String topic,
        String optionA,
        String optionB,
        String optionC,
        String optionD,
        DifficultyLevel difficultyLevel,
        int marks) {

    public static QuestionResponse from(AssessmentQuestion question) {
        return new QuestionResponse(
                question.getId(),
                question.getAssessment().getId(),
                question.getQuestionText(),
                question.getTechnology(),
                question.getTopic(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD(),
                question.getDifficultyLevel(),
                question.getMarks());
    }
}
