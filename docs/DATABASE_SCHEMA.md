# Database schema

```mermaid
erDiagram
    app_user ||--o| associate_profile : has
    client_account ||--o{ account_skill : requires
    associate_profile ||--o{ associate_skill : has
    associate_profile ||--o{ assessment_result : takes
    assessment ||--o{ assessment_question : contains
    assessment ||--o{ assessment_result : produces
    assessment_result ||--|{ assessment_topic_result : "is split into"
```

## Tables owned by Member 3

Defined in `backend/src/main/resources/schema.sql`. Every `id` is a generated `BIGINT` primary key.

**assessment**

| Column | Type | Notes |
|---|---|---|
| title | VARCHAR(150) | required, unique without upper/lower case |
| description | VARCHAR(500) | optional |
| duration_minutes | INTEGER | 1 to 300 |
| created_at | TIMESTAMPTZ | |

**assessment_question**

| Column | Type | Notes |
|---|---|---|
| assessment_id | BIGINT | foreign key to assessment, deleted with it |
| question_text | VARCHAR(2000) | |
| technology, topic | VARCHAR(100) | indexed together |
| option_a to option_d | VARCHAR(500) | |
| correct_answer | CHAR(1) | A, B, C or D |
| difficulty_level | VARCHAR(10) | EASY, MEDIUM or HARD |
| marks | INTEGER | 1 to 100 |
| created_at | TIMESTAMPTZ | |

**assessment_result**

| Column | Type | Notes |
|---|---|---|
| assessment_id | BIGINT | foreign key to assessment |
| associate_id | BIGINT | foreign key to associate_profile |
| marks_obtained, total_marks | INTEGER | |
| score_percentage | NUMERIC(5,2) | 0 to 100 |
| total_questions, answered_questions, correct_answers | INTEGER | |
| submitted_at | TIMESTAMPTZ | indexed with associate_id |

**assessment_topic_result**

| Column | Type | Notes |
|---|---|---|
| assessment_result_id | BIGINT | foreign key to assessment_result, deleted with it |
| technology, topic | VARCHAR(100) | unique for each result |
| marks_obtained, total_marks | INTEGER | |
| score_percentage | NUMERIC(5,2) | |
| weak_topic | BOOLEAN | true below 60% |
| recommendation | VARCHAR(30) | TOPIC_REVISION, PRACTICE_QUESTIONS or ADVANCED_EXERCISES |

## Shared tables: assumptions to confirm

These belong to Members 1 and 2. Member 3 only reads the columns below. **Ask both members to confirm the names.**

| Table | Columns this module reads | Owner |
|---|---|---|
| client_account | `id`, `account_name` | Member 1 |
| account_skill | `account_id`, `skill_name`, `required_level` | Member 1 |
| app_user | `id`, `full_name` | team |
| associate_profile | `id`, `user_id` | Member 2 |
| associate_skill | `associate_id`, `skill_name`, `current_level` | Member 2 |

If a name is different, change the SQL in `backend/src/main/java/com/prepdeploy/integration/JdbcSharedDataGateway.java`.
If the primary key of `associate_profile` is not `id`, also change the foreign key in `schema.sql`.

Temporary versions of these tables exist only in the `standalone` profile. No passwords are stored:
`app_user.password_hash` is empty in the demo data and is meant for BCrypt hashes from the login module.
