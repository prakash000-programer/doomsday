-- Optional. Creates the standalone tables and demo data without starting the backend:
--   psql -h localhost -U prepdeploy -d prepdeploy -f database/run_all.sql
-- \ir finds files relative to this script, so the current folder does not matter.

\set ON_ERROR_STOP on
\ir ../backend/src/main/resources/shared-standalone-schema.sql
\ir ../backend/src/main/resources/schema.sql
\ir ../backend/src/main/resources/shared-standalone-data.sql
\ir ../backend/src/main/resources/data.sql
