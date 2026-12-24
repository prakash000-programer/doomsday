-- ============================================================================
-- PrepDeploy - Member 2 Standalone Schema Fragment (Associate Profile Module)
-- Branch: feature/associate-profile
--
-- IMPORTANT:
--   Do NOT execute this file before shared tables `app_user` and
--   `client_account` exist in PostgreSQL.
--   The team lead should merge these definitions into database/schema.sql
--   in dependency order:
--     1. app_user (Auth module)
--     2. client_account, account_skill (Member 1)
--     3. associate_profile, associate_skill (Member 2 - this file)
-- ============================================================================

CREATE TABLE IF NOT EXISTS associate_profile (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    selected_account_id BIGINT,
    full_name           VARCHAR(150) NOT NULL,
    email               VARCHAR(150) NOT NULL UNIQUE,
    phone               VARCHAR(30),
    location            VARCHAR(120),
    designation         VARCHAR(120),
    department          VARCHAR(120),
    education           VARCHAR(200),
    experience_years    NUMERIC(4, 1) NOT NULL DEFAULT 0.0
                        CHECK (experience_years >= 0),
    employment_status   VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                        CHECK (employment_status IN (
                            'ACTIVE', 'BENCH', 'IN_TRAINING', 'DEPLOYED', 'INACTIVE'
                        )),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_associate_profile_user
        FOREIGN KEY (user_id) REFERENCES app_user (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_associate_profile_account
        FOREIGN KEY (selected_account_id) REFERENCES client_account (id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS associate_skill (
    id                  BIGSERIAL PRIMARY KEY,
    associate_id        BIGINT NOT NULL,
    skill_name          VARCHAR(100) NOT NULL,
    proficiency_level   INTEGER NOT NULL
                        CHECK (proficiency_level BETWEEN 1 AND 5),
    years_of_experience NUMERIC(4, 1) NOT NULL DEFAULT 0.0
                        CHECK (years_of_experience >= 0),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_associate_skill_profile
        FOREIGN KEY (associate_id) REFERENCES associate_profile (id)
        ON DELETE CASCADE,

    CONSTRAINT uq_associate_skill_exact
        UNIQUE (associate_id, skill_name)
);

-- Indexes for fast lookups and case-insensitive duplicate prevention
CREATE UNIQUE INDEX IF NOT EXISTS uq_associate_profile_email_ci
    ON associate_profile (LOWER(TRIM(email)));

CREATE INDEX IF NOT EXISTS idx_associate_profile_selected_account
    ON associate_profile (selected_account_id);

CREATE INDEX IF NOT EXISTS idx_associate_skill_associate_id
    ON associate_skill (associate_id);

CREATE UNIQUE INDEX IF NOT EXISTS uq_associate_skill_associate_name_ci
    ON associate_skill (associate_id, LOWER(TRIM(skill_name)));

-- Optional reference comments for PostgreSQL inspection tools
COMMENT ON TABLE associate_profile IS 'Member 2: Personal, professional, and selected client account details for associates.';
COMMENT ON COLUMN associate_profile.user_id IS 'FK to app_user.id (1-to-1 with authenticated user).';
COMMENT ON COLUMN associate_profile.selected_account_id IS 'FK to client_account.id (nullable until associate selects a target client account).';
COMMENT ON TABLE associate_skill IS 'Member 2: Associate technical skills with proficiency 1 (Awareness) to 5 (Expert).';
COMMENT ON COLUMN associate_skill.proficiency_level IS '1=Awareness, 2=Beginner, 3=Intermediate, 4=Advanced, 5=Expert.';
