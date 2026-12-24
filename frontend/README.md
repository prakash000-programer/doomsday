# Frontend, Member 3

React 18 with Vite.

```bash
npm install
```

```bash
npm run dev
```

Open http://localhost:5173. Calls to `/api` go to http://localhost:8080. For another address, create
`frontend/.env.local` with `BACKEND_URL=http://localhost:9090`.

| Route | Page |
|---|---|
| `/` | `AssessmentPage`: available assessments and past attempts |
| `/assessments/:assessmentId/take` | `AssessmentQuestionsPage`: questions, timer, answer sheet, submit |
| `/results/:resultId` | `AssessmentResultPage`: total, topic scores, recommendations |
| `/skill-gap` | `SkillGapPage`: required and current levels, weak topics |
| `/question-bank` | `QuestionBankPage`: add, edit, delete and filter questions |

- `services/api.js` is the only file that calls `fetch`. Other services build on it.
- `context/AssociateContext.jsx` says who is using the app. Replace the picker there when login exists.
- All styles are in `styles/assessment.css`.
- An unfinished attempt is kept in `sessionStorage`, so a refresh keeps the answers and the clock.
