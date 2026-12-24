# Member 3 module documentation

## 1. Skill gap

`skillGap = requiredLevel - currentLevel`

Levels: 1 Awareness, 2 Beginner, 3 Intermediate, 4 Advanced, 5 Expert.

| Gap | Category code | Meaning |
|---|---|---|
| 0 or less | `REQUIREMENT_MET` | Requirement met |
| 1 | `INTERMEDIATE_REVISION` | Intermediate revision |
| 2 | `STRUCTURED_PRACTICE` | Structured practice |
| 3 or more | `BEGINNER_TO_ADVANCED_PATH` | Beginner-to-advanced learning path |

Example: Java required 4, associate has 2. Gap = 4 - 2 = 2, so structured practice.

Rules that the formula does not cover:

- If the associate has no record of a required skill, the current level is 0.
- Skill names are compared without upper/lower case and outer spaces, so `java` matches `Java`.
- Skills the account does not need are ignored.

Code: `SkillGapService`.

## 2. Scoring

`scorePercentage = (marksObtained / totalMarks) * 100`, rounded to 2 decimals.

What happens on submit:

1. The assessment and the associate must exist (else 404).
2. The assessment must have questions (else 409).
3. Every question id must belong to the assessment, and appear once (else 400).
4. Each answer is compared with the correct answer **on the server**.
5. Marks are added up in total and per topic.
6. Each topic gets a percentage, a weak flag and a recommendation.
7. The result and its topic rows are saved in one transaction and returned.

Worked example with three questions:

| Question | Topic | Marks | Answer |
|---|---|---|---|
| 1 | OOP | 2 | wrong |
| 2 | OOP | 3 | correct |
| 3 | Collections | 5 | not answered |

- Total: 3 of 10, so 3 / 10 * 100 = 30%.
- OOP: 3 of 5 = 60%, so practice questions. It is not weak, because 60 is not below 60.
- Collections: 0 of 5 = 0%, so weak.

An unanswered question earns 0 but still counts in the total. An empty submission is accepted and scores 0,
because that is what happens when time runs out.

Code: `AssessmentScoringService`. It has no database access, which makes it easy to test.

## 3. Recommendations and weak topics

| Topic score | Recommendation code | Weak |
|---|---|---|
| Below 60% | `TOPIC_REVISION` | yes |
| 60% to 75%, both included | `PRACTICE_QUESTIONS` | no |
| Above 75% | `ADVANCED_EXERCISES` | no |

For an account, only the **newest** score of each topic counts. If an associate retakes an assessment and passes
Collections, it is no longer weak. Topics in technologies that the account does not need are left out.
The technology of a question must therefore have the same name as the skill, for example `Spring Boot`.

## 4. Design decisions

- **Correct answers stay on the server.** `QuestionResponse` has no such field, and a test checks the JSON.
  When editing a question, you must choose the correct answer again.
- **Results are snapshots.** Marks are stored, so editing a question later does not change old results.
- **Shared data goes through one interface**, `SharedDataGateway`. There are no copies of `AccountSkill` or `AssociateSkill`.

## 5. Tests

| Test class | Covers |
|---|---|
| `AssessmentScoringServiceTest` | Totals, topic scores, weak topics, thresholds, empty, duplicate and unknown answers, zero marks |
| `SkillGapServiceTest` | Gap formula and categories, level above requirement, unknown ids, retakes |
| `AssessmentServiceTest` | Saving a result, missing assessment, no questions, duplicate title |
| `AssessmentControllerTest` | Status codes, validation messages, correct answer not exposed |

`docs/api-smoke-test.sh` checks the running application with a real database.
Correct answers for the demo questions are in `docs/SAMPLE_ANSWER_KEY.md`.

## 6. Assumptions

1. Authentication belongs to another part of the project. The associate id comes from the picker for now.
2. The names of the shared tables come from the project brief. Their columns are assumptions (see `DATABASE_SCHEMA.md`).
3. One question belongs to one assessment.
4. Attempts are unlimited, and all of them are kept.
