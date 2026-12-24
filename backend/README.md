# Backend, Member 3

Spring Boot 3.5 on Java 17. Request flow: Controller, DTO, Service, Repository, PostgreSQL.

```bash
mvn spring-boot:run
```

```bash
mvn test
```

| Package | Contents |
|---|---|
| `controller` | REST endpoints, no business logic |
| `dto` | Request and response records. Entities are never returned |
| `service` | Business rules. `AssessmentScoringService` and `SkillGapService` hold the formulas |
| `repository` | Spring Data JPA queries |
| `entity` | The four tables of Member 3, plus enums |
| `integration` | The only place that reads Member 1 and 2 data |
| `exception` | One error format for all endpoints |

Profiles, set with `SPRING_PROFILES_ACTIVE`:

- `standalone` (default): creates temporary shared tables and demo data.
- `integrated`: creates only the Member 3 tables. The team's shared tables must already exist.

Settings: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`.
