# Member 2 – Associate Profile Module Integration Contracts

**Owner:** Member 2 – Associate Profile Developer  
**Branch:** `feature/associate-profile`  
**Scope:** Associate Profile Management, Associate Technical Skills, and Skill Gap Analysis  
**Isolation Guarantee:** Zero existing shared files or other members' files were modified on this branch.

---

## 1. Files Owned by Member 2 (Created on `feature/associate-profile`)

### Database (Standalone Fragment)
- `database/member2_associate_profile.sql` — DDL for `associate_profile` and `associate_skill` (merge into `database/schema.sql` after `app_user` and `client_account`).

### Backend (`com.prepdeploy`)
- **Entities & Enum:** `entity/EmploymentStatus.java`, `entity/AssociateProfile.java`, `entity/AssociateSkill.java`
- **Repositories:** `repository/AssociateProfileRepository.java`, `repository/AssociateSkillRepository.java`
- **DTOs:** `dto/associate/*.java`
- **Exceptions (scoped strictly to Member 2 controllers):**
  - `exception/AssociateNotFoundException.java`
  - `exception/AssociateSkillNotFoundException.java`
  - `exception/DuplicateAssociateProfileException.java`
  - `exception/DuplicateAssociateSkillException.java`
  - `exception/AccountIntegrationUnavailableException.java`
  - `exception/InvalidAssociateRequestException.java`
  - `exception/AssociateExceptionHandler.java` (`@RestControllerAdvice(assignableTypes = { ... })`)
- **Services & Port Interface:**
  - `service/AccountRequirementProvider.java` (port interface for Member 1's Client Account data)
  - `service/UnconfiguredAccountRequirementProvider.java` (fails clearly with HTTP `503` instead of using mock data until Member 1's adapter bean is registered)
  - `service/AssociateProfileService.java`
  - `service/AssociateSkillService.java`
  - `service/SkillAnalysisService.java`
- **Controllers:**
  - `controller/AssociateProfileController.java` (`/api/v1/associates`)
  - `controller/AssociateSkillController.java` (`/api/v1/associates/{associateId}/skills`)
  - `controller/SkillAnalysisController.java` (`/api/v1/associates/{associateId}/skill-analysis`)
- **Tests:** `src/test/java/com/prepdeploy/service/{AssociateProfileServiceTest,AssociateSkillServiceTest,SkillAnalysisServiceTest}.java`, `controller/AssociateProfileControllerTest.java`

### Frontend (`frontend/src/`)
- `utils/proficiency.js`
- `services/associateService.js`
- `styles/associate.css` (all classes prefixed with `.pd-assoc-` to prevent style collisions)
- `components/associate/{AssociateForm,SkillForm,SkillList,SkillComparison}.jsx`
- `pages/{AssociateRegistration,AssociateProfile,AssociateDashboard}.jsx`
- Tests: `utils/proficiency.test.js`, `components/associate/AssociateSkillFlow.test.jsx`, `pages/AssociateDashboard.test.jsx`

---

## 2. Shared Files NOT Modified (Required Team Setup to Run)

Because this branch intentionally avoids editing shared files, the team lead / integration PR must provide:

1. **`backend/pom.xml`** (Java 17, Spring Boot 3.x parent):
   - `spring-boot-starter-web`
   - `spring-boot-starter-data-jpa`
   - `spring-boot-starter-validation`
   - `org.postgresql:postgresql` (runtime)
   - `spring-boot-starter-security` (when Auth merges)
   - `spring-boot-starter-test` (test)
2. **`backend/src/main/java/com/prepdeploy/PrepDeployApplication.java`**:
   - Standard `@SpringBootApplication` class with `main(String[] args)`.
3. **`backend/src/main/resources/application.properties`**:
   - PostgreSQL datasource URL, credentials via environment variables, JPA config (`spring.jpa.hibernate.ddl-auto=validate` when `schema.sql` manages DDL).
4. **`database/schema.sql`**:
   - Include `app_user` (Auth), `client_account` & `account_skill` (Member 1), then merge `database/member2_associate_profile.sql`.
5. **`frontend/package.json`**:
   - Fix `"build": "vite"` → `"build": "vite build"`.
   - Install `axios` (or confirm fetch-compatible wrapper in `api.js`), plus `vitest`, `@testing-library/react`, `@testing-library/jest-dom`, `jsdom` for frontend tests.
6. **`frontend/src/services/api.js`**:
   - Must default-export a configured Axios instance with `baseURL` pointing to `/api/v1` (e.g., `import.meta.env.VITE_API_BASE_URL || '/api/v1'`) and auth token request interceptor.
7. **`frontend/src/App.jsx` & `frontend/src/main.jsx`**:
   - Wire routes for Member 2's pages:
     - `/associate` → `<AssociateDashboard />`
     - `/associate/register` → `<AssociateRegistration />`
     - `/associate/profile` → `<AssociateProfile />`
   - Import `./styles/associate.css` (already imported by Member 2 pages as well).
   - Provide `availableAccounts` / `onFetchAccounts` prop from Member 1's module (`GET /api/v1/accounts`) when ready; `associateService.getAvailableAccounts()` also calls `/api/v1/accounts` automatically.

---

## 3. Dependency Contracts with Other Modules

### A. Dependency on Auth Module (`app_user`)
- **Database FK:** `associate_profile.user_id` → `app_user(id)` (`UNIQUE`, `ON DELETE CASCADE`).
- **Why `AssociateProfile` stores `userId` (`Long`) instead of `AppUser` entity:** Avoids compile coupling and duplicate entity conflicts while `feature/auth` is unmerged.
- **Security Integration Action Required on Merge:**
  - Protect `/api/v1/associates/**` in `SecurityConfig`.
  - Allow `ASSOCIATE` to manage only their own profile (`associate.userId == authenticatedUser.id`).
  - Allow `ADMIN` and `TRAINER` read access to profiles/skills/analysis (and `ADMIN` delete if permitted).
  - Bind `userId` from the authenticated principal (`SecurityContextHolder`) instead of trusting a client-supplied `userId` in production.

### B. Dependency on Member 1 (`client_account`, `account_skill`)
- **Database FK:** `associate_profile.selected_account_id` → `client_account(id)` (`ON DELETE SET NULL`).
- **Java Integration Adapter:** Once Member 1 merges `ClientAccountRepository` and `AccountSkillRepository`, add one adapter class implementing `com.prepdeploy.service.AccountRequirementProvider`:

```java
@Component
public class ClientAccountRequirementAdapter implements AccountRequirementProvider {
    private final ClientAccountRepository accountRepository;
    private final AccountSkillRepository accountSkillRepository;

    // Implement:
    // - getAccountSummary(Long accountId) -> Optional<AccountSummary>
    // - getRequiredSkills(Long accountId) -> List<RequiredSkill>
    // - accountExists(Long accountId)     -> boolean
}
```

- **Automatically Replaces Fallback:** `UnconfiguredAccountRequirementProvider` uses `@ConditionalOnMissingBean(AccountRequirementProvider.class)`, so registering the adapter above switches Member 2 live to Member 1's PostgreSQL tables with zero changes to Member 2 code.
- **Frontend Account List Endpoint Expected from Member 1:**
  - `GET /api/v1/accounts` returning `{ data: [{ id, accountName, description, passMark }] }` or plain array `[{ id, accountName, description, passMark }]` (Member 2 UI handles both formats safely).

### C. Downstream Consumers (Modules 4, 5, 6, 7)
Downstream modules can call Member 2's REST APIs or inject `AssociateProfileService`, `AssociateSkillService`, and `SkillAnalysisService`:
- `GET /api/v1/associates/{associateId}` → associate personal, professional & selected account metadata.
- `GET /api/v1/associates/{associateId}/skills` → normalized skill list (`skillName`, `proficiencyLevel`, `yearsOfExperience`).
- `GET /api/v1/associates/{associateId}/skill-analysis` → missing skills, weak skills, critical gaps, `skillCoveragePercentage`, and per-skill recommendations.

---

## 4. Member 2 REST API Summary

| Method | Endpoint | Purpose | Success Status |
| --- | --- | --- | --- |
| `POST` | `/api/v1/associates` | Create associate profile | `201 Created` |
| `GET` | `/api/v1/associates` | List all associate profiles | `200 OK` |
| `GET` | `/api/v1/associates/{id}` | Get associate profile by ID | `200 OK` |
| `GET` | `/api/v1/associates/by-user/{userId}` | Get associate profile by `app_user.id` | `200 OK` |
| `PUT` | `/api/v1/associates/{id}` | Update personal & professional profile | `200 OK` |
| `PUT` | `/api/v1/associates/{id}/account` | Select / clear target client account | `200 OK` |
| `DELETE` | `/api/v1/associates/{id}` | Delete associate profile | `200 OK` |
| `GET` | `/api/v1/associates/{associateId}/skills` | List associate technical skills | `200 OK` |
| `POST` | `/api/v1/associates/{associateId}/skills` | Add technical skill (proficiency 1–5) | `201 Created` |
| `PUT` | `/api/v1/associates/{associateId}/skills/{skillId}` | Update skill proficiency / experience | `200 OK` |
| `DELETE` | `/api/v1/associates/{associateId}/skills/{skillId}` | Remove technical skill | `200 OK` |
| `GET` | `/api/v1/associates/{associateId}/skill-analysis` | Compare associate skills vs selected account requirements (optional `?accountId=`) | `200 OK` |

### Skill Gap Formula & Rules
- `gap = requiredLevel - currentLevel` (`currentLevel = 0` when skill is missing)
- `gap <= 0` → `SATISFIED` — `"Skill requirement satisfied."`
- `gap == 1` → `WEAK` — `"Intermediate revision recommended."`
- `gap == 2` → `WEAK` — `"Structured practice recommended."`
- `gap >= 3` → `CRITICAL_GAP` (if missing/high gap) — `"Beginner-to-advanced learning path recommended."` (specifically: `status` is `MISSING` when `currentLevel == 0` and `WEAK` when `0 < currentLevel < requiredLevel`; `critical` flag is reported separately from Member 1's `account_skill.critical`).
- `skillCoveragePercentage = (satisfiedSkills / totalRequiredSkills) * 100` (rounded to 2 decimals; `100.0` if account has 0 required skills? Actually `0.0` when `totalRequiredSkills == 0` — clearly flagged so dashboards don't show misleading `100%` for unconfigured accounts!).
