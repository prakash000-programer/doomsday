-- Run once as the PostgreSQL administrator:
--   psql -U postgres -f database/setup_database.sql
-- psql asks for a password. Use the same one as DB_PASSWORD in your .env file.

\prompt 'Password for the new user prepdeploy: ' app_password
CREATE USER prepdeploy WITH PASSWORD :'app_password';
CREATE DATABASE prepdeploy OWNER prepdeploy;
