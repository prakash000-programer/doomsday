# Integration guide for Member 4

Member 3 says **which topics are weak**. Member 4 decides **which learning resources to show**.

## The endpoint

```bash
curl http://localhost:8080/api/v1/skill-gaps/101/201/weak-topics
```

101 is the associate and 201 is the client account.

```json
{
  "associateId": 101,
  "assessmentResultId": 501,
  "weakTopics": [
    {
      "assessmentResultId": 501,
      "technology": "Java",
      "topic": "Collections",
      "scorePercentage": 45.00,
      "weakTopic": true,
      "recommendation": "TOPIC_REVISION"
    },
    {
      "assessmentResultId": 498,
      "technology": "Java",
      "topic": "Exception Handling",
      "scorePercentage": 55.00,
      "weakTopic": true,
      "recommendation": "TOPIC_REVISION"
    }
  ]
}
```

| Field | Meaning |
|---|---|
| `assessmentResultId` (top) | Newest result that was used |
| `assessmentResultId` (in a topic) | Result in which this topic was last scored. It can be older |
| `technology` + `topic` | Use both to find resources. "Basics" can exist in Java and in SQL |
| `scorePercentage` | 0 to 100. The lowest score comes first |
| `weakTopic` | Always true in this list |
| `recommendation` | Always `TOPIC_REVISION` in this list |

Compared with the example in the project brief, each topic also has `assessmentResultId` and `weakTopic`.

## Three cases to handle

| Response | Meaning | Suggestion |
|---|---|---|
| `weakTopics` has items | Tested, needs revision | Show resources for these topics |
| `weakTopics` empty, `assessmentResultId` is a number | Tested, nothing weak | Say so |
| `weakTopics` empty, `assessmentResultId` is `null` | **Not tested yet** | Ask the associate to take an assessment |

An unknown associate or account returns 404.

## Other endpoints you may want

- `GET /api/v1/assessments/results/{resultId}/weak-topics`: the same shape for one attempt.
- `GET /api/v1/assessments/results/{resultId}`: every topic, including `PRACTICE_QUESTIONS` and `ADVANCED_EXERCISES`.

## From Java, inside the same application

The project is a modular monolith, so no HTTP call is needed. Inject the service:

```java
package com.prepdeploy.service;

import com.prepdeploy.dto.WeakTopicResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LearningRecommendationService {

    private final SkillGapService skillGapService;

    public LearningRecommendationService(SkillGapService skillGapService) {
        this.skillGapService = skillGapService;
    }

    public List<WeakTopicResponse> topicsToRevise(Long associateId, Long accountId) {
        return skillGapService.getWeakTopics(associateId, accountId).weakTopics();
    }
}
```

This class is only an example of the call. It is not part of this package.
Do not read `assessment_topic_result` directly, or you will miss the rule that only the newest score counts.

## Changing the contract

`WeakTopicsResponse.java` and `WeakTopicResponse.java` define it. Members 3 and 4 should agree before renaming or removing a field.
