# Candidate Matcher API

Java + Javalin + JPA/Hibernate + JWT.

## Run
- `mvn clean package` (or run `Main`)
- Server: `http://localhost:7070/api`
- Seed user: **admin / test123** (demo data included)

## Login (JWT)
**POST** `/api/auth/login`
```json
{ "username": "admin", "password": "test123" }
```
Use header: `Authorization: Bearer <token>`

## Endpoints
**Public**
- `GET /api/candidates`
  - Filter: `?category=PROG_LANG|DB|DEVOPS|FRONTEND|TESTING|DATA|FRAMEWORK` (US-4)
- `GET /api/candidates/{id}` → skills enriched with popularity & salary (US-5)
- `GET /api/reports/candidates/top-by-popularity` → `{ candidateId, candidateName, averagePopularity }` (US-6)

**Admin**
- `POST /api/candidates`
- `PUT /api/candidates/{id}`
- `DELETE /api/candidates/{id}`
- `PUT /api/candidates/{candidateId}/skills/{skillId}` (link skill) (US-3)

## External API (US-5)
Calls once per candidate:  
`https://apiprovider.cphbusinessapps.dk/api/v1/skills/stats?slugs=...`  
Unknown skills → `popularityScore` / `averageSalary` stay `null`.

## Tests (US-7)
RestAssured: list, get-by-id (+enrichment), filter, create/update/delete, link, report.

## PR Links (fill after pushing)
Repo: https://github.com/AsgerSH/Exam-Candidate-Skill-API
- US-1: Entities & Hibernate — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/1
- US-2: DAO & DTO — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/2
- US-3: REST & link — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/3
- US-4: Filter — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/4
- US-5: Enrichment — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/5
- US-6: Report — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/6
- US-6.1: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/7
- US-7: Tests — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/8
- US-8: Security — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/9
- Cleanup: Cleanup — PR: https://github.com/AsgerSH/Exam-Candidate-Skill-API/pull/10

## Status
✅ US-1 … US-8 implemented (see PRs).
