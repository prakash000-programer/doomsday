# Setup and execution guide

Run every command from the project root unless it says otherwise. On Windows, use Git Bash or PowerShell.

## A. Docker (easiest)

1. Install Docker Desktop and start it.
2. Create the settings file, then change `DB_PASSWORD` in it.

   ```bash
   cp .env.example .env
   ```

3. Build and start. The first time takes a few minutes, because it downloads everything.

   ```bash
   docker compose up --build
   ```

4. Open http://localhost:3000.

| Task | Command |
|---|---|
| Start in the background | `docker compose up --build -d` |
| See what is running | `docker compose ps` |
| Follow all logs | `docker compose logs -f` |
| Follow one log | `docker compose logs -f backend` |
| Open the database | `docker compose exec db psql -U prepdeploy -d prepdeploy` |
| Stop, keep the data | `docker compose down` |
| Stop and **delete all data** | `docker compose down -v` |

## B. Without Docker

Check the tools first: `java -version` (17 or newer), `mvn -version`, `node -v` (20 or newer), `psql --version`.

1. Create `.env` as in part A.
2. Create the database. It asks for the password that you put in `.env`.

   ```bash
   psql -U postgres -f database/setup_database.sql
   ```

3. Start the backend. Wait for the line "Started PrepDeployApplication".

   ```bash
   cd backend
   mvn spring-boot:run
   ```

4. In a second terminal, start the frontend and open http://localhost:5173.

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## C. Try it

1. Choose Priya Raman in the header.
2. Start Core Java, answer a few questions and submit.
3. Look at the topic scores, then select "See skill gap".
4. Priya now has weak topics for Meridian Bank. This is the data that Member 4 receives.

## D. Tests

```bash
cd backend
mvn test
```

With the backend running, from the project root:

```bash
bash docs/api-smoke-test.sh
```

## E. Add this module to the team repository

Extract the ZIP next to the place where you want the team repository, then run these commands from that folder.

1. Get the repository and create your branch.

   ```bash
   git clone https://github.com/prakash000-programer/doomsday.git
   ```

   ```bash
   cd doomsday
   ```

   ```bash
   git switch -c feature/assessment-skill-analysis
   ```

   If the branch already exists on GitHub, use `git switch feature/assessment-skill-analysis` instead.

2. Copy the module in (Git Bash). The dot at the end of the first path also copies hidden files.

   ```bash
   cp -r ../PrepDeploy_Member3_Assessment_Module/. .
   ```

3. Keep the team's own README, and its committed build files if you built the module first.

   ```bash
   git restore README.md backend/target
   ```

4. Check the list, then commit and push. `.env` must not be in the list.

   ```bash
   git add .
   ```

   ```bash
   git status
   ```

   ```bash
   git commit -m "Add assessment and skill gap module (Member 3)"
   ```

   ```bash
   git push -u origin feature/assessment-skill-analysis
   ```

5. On GitHub, select "Compare & pull request", with `main` as the base. Ask for a review. Do not push to `main`.

### Files that other members may also change

When this was written, `main` held one-line placeholders for the files below. The module needs working versions, so the
branch fills them in. If a teammate fills them too, Git reports a conflict: keep both parts, do not simply take one side.

- `backend/pom.xml`, `backend/Dockerfile`, `backend/src/main/resources/application.properties`, `PrepDeployApplication.java`
- `frontend/package.json`, `vite.config.js`, `index.html`, `src/main.jsx`, `src/App.jsx`, `src/services/api.js`, `Dockerfile`, `nginx.conf`
- `docker-compose.yml`, `.env.example`, `.gitignore`, `database/README.md`

### Switch to the team's real tables

1. Confirm the column names in `DATABASE_SCHEMA.md` with Members 1 and 2.
2. Change `JdbcSharedDataGateway` where they differ.
3. Set `SPRING_PROFILES_ACTIVE=integrated`. The temporary tables and demo data are then not loaded.
4. Use an empty database, not one that was created with the `standalone` profile.
5. Make sure the shared tables are created **before** `schema.sql` runs, because it has a foreign key to `associate_profile`.

## F. Problems and fixes

| Problem | Fix |
|---|---|
| `Copy .env.example to .env and set DB_PASSWORD` | Do step A2 |
| `Could not resolve placeholder 'DB_PASSWORD'` | `.env` is missing, or you did not start Maven from `backend/` |
| `password authentication failed` in Docker | The password was changed after the first start. Restore the old one, or run `docker compose down -v` (deletes data) |
| `port is already allocated` | Change `DB_PORT`, `BACKEND_PORT` or `FRONTEND_PORT` in `.env` |
| Page says "The backend is not answering" | Start the backend, then read its log |
| `Schema-validation: missing column` or `wrong column type` | A table was made by an older script. In development, reset with `docker compose down -v` (deletes data) |
| `relation "associate_profile" does not exist` | The `integrated` profile is on, but the shared tables were not created yet |
