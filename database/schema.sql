-- PrepDeploy database schema

-- Module 5 (Mock Interview): Technology-specific interview question bank
CREATE TABLE IF NOT EXISTS interview_question (
    id              BIGSERIAL PRIMARY KEY,
    technology      VARCHAR(100) NOT NULL,
    topic           VARCHAR(100) NOT NULL,
    difficulty      VARCHAR(20)  NOT NULL,
    question_text   TEXT         NOT NULL,
    max_marks       INTEGER      NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_interview_question_difficulty
        CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    CONSTRAINT chk_interview_question_max_marks
        CHECK (max_marks >= 1 AND max_marks <= 100)
);

CREATE INDEX IF NOT EXISTS idx_interview_question_technology
    ON interview_question (technology);

CREATE INDEX IF NOT EXISTS idx_interview_question_active_filters
    ON interview_question (active, technology, topic, difficulty);

-- Module 5 (Mock Interview): Interview sessions
-- NOTE: associate_id and trainer_id will be linked via FK once shared app_user/associate_profile tables are added.
CREATE TABLE IF NOT EXISTS mock_interview (
    id               BIGSERIAL PRIMARY KEY,
    associate_id     BIGINT        NOT NULL,
    trainer_id       BIGINT,
    technology       VARCHAR(100)  NOT NULL,
    status           VARCHAR(30)   NOT NULL DEFAULT 'IN_PROGRESS',
    obtained_marks   NUMERIC(7, 2),
    maximum_marks    NUMERIC(7, 2) NOT NULL,
    total_score      NUMERIC(5, 2),
    overall_feedback TEXT,
    started_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at     TIMESTAMP,
    evaluated_at     TIMESTAMP,
    CONSTRAINT chk_mock_interview_status
        CHECK (status IN ('IN_PROGRESS', 'SUBMITTED', 'UNDER_REVIEW', 'EVALUATED')),
    CONSTRAINT chk_mock_interview_max_marks
        CHECK (maximum_marks > 0),
    CONSTRAINT chk_mock_interview_total_score
        CHECK (total_score IS NULL OR (total_score >= 0 AND total_score <= 100))
);

CREATE INDEX IF NOT EXISTS idx_mock_interview_associate
    ON mock_interview (associate_id, started_at DESC);

CREATE INDEX IF NOT EXISTS idx_mock_interview_trainer_status
    ON mock_interview (trainer_id, status);

-- Module 5 (Mock Interview): Per-question answers and trainer evaluation
CREATE TABLE IF NOT EXISTS mock_interview_answer (
    id                BIGSERIAL PRIMARY KEY,
    mock_interview_id BIGINT       NOT NULL,
    question_id       BIGINT       NOT NULL,
    answer_text       TEXT,
    marks_awarded     NUMERIC(6, 2),
    trainer_feedback  TEXT,
    submitted_at      TIMESTAMP,
    evaluated_at      TIMESTAMP,
    CONSTRAINT fk_mock_interview_answer_interview
        FOREIGN KEY (mock_interview_id) REFERENCES mock_interview (id) ON DELETE CASCADE,
    CONSTRAINT fk_mock_interview_answer_question
        FOREIGN KEY (question_id) REFERENCES interview_question (id),
    CONSTRAINT uq_mock_interview_question
        UNIQUE (mock_interview_id, question_id),
    CONSTRAINT chk_mock_interview_answer_marks
        CHECK (marks_awarded IS NULL OR marks_awarded >= 0)
);

CREATE INDEX IF NOT EXISTS idx_mock_interview_answer_interview
    ON mock_interview_answer (mock_interview_id);
