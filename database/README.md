# Database scripts

You normally do not run anything here. The backend creates its tables when it starts.
The scripts are for setup without Docker, and for looking at the data.

| File | Purpose |
|---|---|
| `setup_database.sql` | Creates the `prepdeploy` user and database (setup without Docker) |
| `run_all.sql` | Creates every standalone table and loads the demo data by hand, without the backend |
| `verification_queries.sql` | Shows results, topic scores, weak topics and skill gaps |

The table definitions are kept in one place, `backend/src/main/resources/`, so two copies can never disagree:

| File | Owner |
|---|---|
| `schema.sql` | Member 3: the four assessment tables |
| `data.sql` | Member 3: demo assessments and questions |
| `shared-standalone-schema.sql` | Temporary copies of Member 1 and 2 tables |
| `shared-standalone-data.sql` | Demo people, accounts and skills |

See `docs/DATABASE_SCHEMA.md` for every column.
