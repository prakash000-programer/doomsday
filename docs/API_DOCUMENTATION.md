# API documentation

Base URL: `http://localhost:8080/api/v1`. All bodies are JSON with camelCase names.

| Method | Path | Success | Purpose |
|---|---|---|---|
| POST | `/assessments` | 201 | Create an assessment |
| GET | `/assessments` | 200 | List assessments |
| GET | `/assessments/{assessmentId}` | 200 | One assessment |
| GET | `/assessments/{assessmentId}/questions` | 200 | Questions, without correct answers |
| POST | `/assessments/{assessmentId}/submit` | 201 | Mark and store a submission |
| GET | `/assessments/results?associateId={id}` | 200 | All results of an associate, newest first |
| GET | `/assessments/results/{resultId}` | 200 | One result |
| GET | `/assessments/results/{resultId}/weak-topics` | 200 | Weak topics of one result |
| POST | `/assessment-questions` | 201 | Create a question |
| GET | `/assessment-questions` | 200 | List questions, with optional filters |
| GET | `/assessment-questions/{questionId}` | 200 | One question |
| PUT | `/assessment-questions/{questionId}` | 200 | Replace a question |
| DELETE | `/assessment-questions/{questionId}` | 204 | Delete a question |
| GET | `/skill-gaps/options` | 200 | Associate and account names for the pickers (temporary) |
| GET | `/skill-gaps/{associateId}/{accountId}` | 200 | Skill gap report |
| GET | `/skill-gaps/{associateId}/{accountId}/weak-topics` | 200 | Current weak topics, for Member 4 |

`/assessments/results?associateId=`, `/assessments/results/{resultId}/weak-topics` and `/skill-gaps/options`
are additions to the project brief.

## Create an assessment

```bash
curl -X POST http://localhost:8080/api/v1/assessments \
  -H "Content-Type: application/json" \
  -d '{"title":"Git Basics","description":"Branches and merges.","durationMinutes":10}'
```

`title` is required and unique (up to 150 characters). `durationMinutes` is 1 to 300. `description` is optional.

```json
{
  "assessmentId": 5,
  "title": "Git Basics",
  "description": "Branches and merges.",
  "durationMinutes": 10,
  "questionCount": 0,
  "totalMarks": 0,
  "technologies": [],
  "topics": []
}
```

## Get questions

```bash
curl http://localhost:8080/api/v1/assessments/1/questions
```

```json
[
  {
    "questionId": 1,
    "assessmentId": 1,
    "questionText": "Which OOP principle hides an object's internal state and exposes it only through methods?",
    "technology": "Java",
    "topic": "OOP",
    "optionA": "Inheritance",
    "optionB": "Encapsulation",
    "optionC": "Polymorphism",
    "optionD": "Abstraction by inheritance",
    "difficultyLevel": "EASY",
    "marks": 1
  }
]
```

## Submit answers

```bash
curl -X POST http://localhost:8080/api/v1/assessments/1/submit \
  -H "Content-Type: application/json" \
  -d '{"associateId":101,"answers":[{"questionId":1,"selectedAnswer":"B"},{"questionId":5,"selectedAnswer":"A"}]}'
```

`selectedAnswer` is `A`, `B`, `C` or `D`. Leave unanswered questions out. `"answers": []` is allowed.

The same body is returned by `GET /assessments/results/{resultId}` (`topicResults` shortened here):

```json
{
  "assessmentResultId": 1,
  "assessmentId": 1,
  "assessmentTitle": "Core Java",
  "associateId": 101,
  "marksObtained": 1,
  "totalMarks": 30,
  "scorePercentage": 3.33,
  "totalQuestions": 16,
  "answeredQuestions": 2,
  "correctAnswers": 1,
  "submittedAt": "2026-12-24T09:00:00Z",
  "topicResults": [
    {
      "technology": "Java",
      "topic": "OOP",
      "marksObtained": 1,
      "totalMarks": 6,
      "scorePercentage": 16.67,
      "weakTopic": true,
      "recommendation": "TOPIC_REVISION"
    }
  ]
}
```

## Manage questions

```bash
curl -X POST http://localhost:8080/api/v1/assessment-questions \
  -H "Content-Type: application/json" \
  -d '{"assessmentId":1,"questionText":"Which keyword creates an object?","technology":"Java","topic":"OOP","optionA":"new","optionB":"make","optionC":"create","optionD":"object","correctAnswer":"A","difficultyLevel":"EASY","marks":1}'
```

Every field is required. `difficultyLevel` is `EASY`, `MEDIUM` or `HARD`. `marks` is 1 to 100. The four options must differ.
PUT uses the same body. Responses look like the question above and never contain `correctAnswer`.

Filters can be combined: `assessmentId`, `technology`, `topic`, `difficultyLevel`.

```bash
curl "http://localhost:8080/api/v1/assessment-questions?technology=Java&topic=Collections"
```

## Skill gap

```bash
curl http://localhost:8080/api/v1/skill-gaps/101/201
```

```json
{
  "associateId": 101,
  "associateName": "Priya Raman",
  "accountId": 201,
  "accountName": "Meridian Bank",
  "totalSkills": 5,
  "skillsMet": 1,
  "skillGaps": [
    { "skillName": "Java", "requiredLevel": 4, "currentLevel": 2, "skillGap": 2, "category": "STRUCTURED_PRACTICE" }
  ]
}
```

The biggest gap comes first (the list is shortened here). Weak topics are described in `MEMBER4_INTEGRATION_GUIDE.md`.

## Errors

Every error has the same shape. `fieldErrors` is filled only when validation fails.

```json
{
  "timestamp": "2026-12-24T09:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Some fields are invalid",
  "path": "/api/v1/assessments",
  "fieldErrors": { "title": "Title is required" }
}
```

| Status | When |
|---|---|
| 400 | Missing or invalid field, option other than A to D, unknown or duplicate question id |
| 404 | Assessment, question, result, associate or account does not exist |
| 405, 415 | Wrong HTTP method, or the body is not JSON |
| 409 | Title already used, or the assessment has no questions |
| 500 | Unexpected error. Details are only in the backend log |
