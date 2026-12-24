package com.prepdeploy.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.prepdeploy.dto.SkillGapCategory;
import com.prepdeploy.dto.SkillGapItemResponse;
import com.prepdeploy.dto.SkillGapResponse;
import com.prepdeploy.dto.WeakTopicResponse;
import com.prepdeploy.dto.WeakTopicsResponse;
import com.prepdeploy.entity.AssessmentResult;
import com.prepdeploy.entity.AssessmentTopicResult;
import com.prepdeploy.exception.ResourceNotFoundException;
import com.prepdeploy.integration.NamedReference;
import com.prepdeploy.integration.SharedDataGateway;
import com.prepdeploy.integration.SkillLevel;
import com.prepdeploy.repository.AssessmentResultRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SkillGapServiceTest {

    private static final long ASSOCIATE_ID = 101L;
    private static final long ACCOUNT_ID = 201L;

    @Mock
    private SharedDataGateway sharedData;
    @Mock
    private AssessmentResultRepository resultRepository;

    private SkillGapService skillGapService;
    private final AssessmentScoringService scoringService = new AssessmentScoringService();

    @BeforeEach
    void setUp() {
        skillGapService = new SkillGapService(sharedData, resultRepository);
        when(sharedData.findAssociate(ASSOCIATE_ID))
                .thenReturn(Optional.of(new NamedReference(ASSOCIATE_ID, "Priya Raman")));
        when(sharedData.findAccount(ACCOUNT_ID))
                .thenReturn(Optional.of(new NamedReference(ACCOUNT_ID, "Meridian Bank")));
    }

    @ParameterizedTest(name = "required {0}, current {1} -> gap {2}, {3}")
    @CsvSource({
            "4, 2,  2, STRUCTURED_PRACTICE",
            "3, 3,  0, REQUIREMENT_MET",
            "2, 5, -3, REQUIREMENT_MET",
            "4, 3,  1, INTERMEDIATE_REVISION",
            "4, 1,  3, BEGINNER_TO_ADVANCED_PATH",
            "5, 0,  5, BEGINNER_TO_ADVANCED_PATH"
    })
    void gapAndCategory(int required, int current, int expectedGap, SkillGapCategory expectedCategory) {
        int gap = skillGapService.calculateGap(required, current);

        assertThat(gap).isEqualTo(expectedGap);
        assertThat(skillGapService.categorize(gap)).isEqualTo(expectedCategory);
    }

    @Test
    @DisplayName("Skills are compared by name and the biggest gap comes first")
    void analyze() {
        when(sharedData.findRequiredSkills(ACCOUNT_ID)).thenReturn(List.of(
                new SkillLevel("Java", 4), new SkillLevel("SQL", 3), new SkillLevel("Docker", 3)));
        when(sharedData.findAssociateSkills(ASSOCIATE_ID)).thenReturn(List.of(
                new SkillLevel(" java", 2), new SkillLevel("SQL", 5), new SkillLevel("Photoshop", 5)));

        SkillGapResponse response = skillGapService.analyze(ASSOCIATE_ID, ACCOUNT_ID);

        assertThat(response.skillGaps()).extracting(SkillGapItemResponse::skillName)
                .containsExactly("Docker", "Java", "SQL");
        assertThat(response.skillGaps()).extracting(SkillGapItemResponse::skillGap).containsExactly(3, 2, -2);
        assertThat(response.skillGaps().get(0).currentLevel()).isZero();
        assertThat(response.totalSkills()).isEqualTo(3);
        assertThat(response.skillsMet()).isEqualTo(1);
    }

    @Test
    @DisplayName("Unknown associate or account is reported as not found")
    void unknownIds() {
        assertThatThrownBy(() -> skillGapService.analyze(999L, ACCOUNT_ID))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Associate 999");
        assertThatThrownBy(() -> skillGapService.analyze(ASSOCIATE_ID, 999L))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Account 999");
    }

    @Test
    @DisplayName("Only the newest score of a topic decides whether it is weak")
    void retakeClearsWeakTopic() {
        when(sharedData.findRequiredSkills(ACCOUNT_ID)).thenReturn(List.of(new SkillLevel("Java", 4)));
        AssessmentResult newest = result(502, topic("Java", "Collections", 80), topic("Java", "OOP", 40));
        AssessmentResult older = result(501, topic("Java", "Collections", 45), topic("Java", "Generics", 30));
        when(resultRepository.findAllWithTopicsByAssociateId(ASSOCIATE_ID)).thenReturn(List.of(newest, older));

        WeakTopicsResponse response = skillGapService.getWeakTopics(ASSOCIATE_ID, ACCOUNT_ID);

        assertThat(response.assessmentResultId()).isEqualTo(502);
        assertThat(response.weakTopics()).extracting(WeakTopicResponse::topic).containsExactly("Generics", "OOP");
        assertThat(response.weakTopics()).extracting(WeakTopicResponse::assessmentResultId)
                .containsExactly(501L, 502L);
    }

    @Test
    @DisplayName("Technologies the account does not need are left out")
    void otherTechnologiesIgnored() {
        when(sharedData.findRequiredSkills(ACCOUNT_ID)).thenReturn(List.of(new SkillLevel("Java", 4)));
        when(resultRepository.findAllWithTopicsByAssociateId(ASSOCIATE_ID))
                .thenReturn(List.of(result(501, topic("React", "Hooks", 10))));

        WeakTopicsResponse response = skillGapService.getWeakTopics(ASSOCIATE_ID, ACCOUNT_ID);

        assertThat(response.assessmentResultId()).isNull();
        assertThat(response.weakTopics()).isEmpty();
    }

    private AssessmentTopicResult topic(String technology, String topic, int percentage) {
        BigDecimal score = BigDecimal.valueOf(percentage);
        return new AssessmentTopicResult(technology, topic, percentage, 100, score,
                scoringService.isWeak(score), scoringService.recommendFor(score));
    }

    private AssessmentResult result(long id, AssessmentTopicResult... topics) {
        AssessmentResult result = new AssessmentResult();
        result.setId(id);
        result.setAssociateId(ASSOCIATE_ID);
        for (AssessmentTopicResult topic : topics) {
            result.addTopicResult(topic);
        }
        return result;
    }
}
