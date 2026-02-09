# Mentorship Onboarding UI Portal — Backend Architecture & Implementation Plan

**Version:** 1.0  
**Tech Stack:** Java 17, Spring Boot 3.x, Kafka (where required), MySQL (primary), Cassandra (optional analytics/events)  
**Constraint:** No frontend changes; backend APIs must align with existing frontend types and flows.

---

## 1. Executive Summary

This document defines the **backend architecture and implementation plan** for the Mentorship Onboarding UI Portal. The frontend (React + MUI + Vite) already exists with defined types, mocks, and pages. The backend will provide REST APIs and event-driven flows that match those contracts, implementing the SRS functional and non-functional requirements.

---

## 2. Frontend Reference (API Contract Alignment)

The frontend defines the following **domain model** (see `frontend/src/types/index.ts` and `frontend/src/mocks/index.ts`). Backend DTOs and persistence must align.

| Frontend Type / Concept | Backend Responsibility |
|-------------------------|-------------------------|
| `User`, `UserRole` (SuperAdmin, Admin, Mentor, Mentee) | Auth service, user management, RBAC |
| `MentorshipProgram` | Program CRUD, date ranges, active flag |
| `MentorMapping` | Assign mentor to mentee (manual/auto), program-scoped |
| `Mentor`, `Mentee`, `MenteeStatus` | User profiles, role-specific attributes |
| `Task`, `TaskStatus`, `TaskPriority` | Task CRUD, assignment, status updates |
| `Milestone` | Milestones linked to programs/journeys |
| `LearningJourney` | Aggregation: mentee + tasks + milestones + 30/60/90 progress |
| `Feedback`, `FeedbackType`, `Assessment` | Mentor feedback and periodic assessments |
| `Notification`, `NotificationType` | Notifications + optional real-time (SSE/WebSocket later) |
| `Badge`, `BadgeType`, `LeaderboardEntry` | Gamification service |
| `PerformancePortfolio`, `ProjectArtifact`, `OutcomeMetric` | Talent discovery, evidence repository |
| `EngagementHeatmap`, `PredictiveRisk`, `ProfessionalismScore` | Analytics / reporting (can be async) |
| `AdminDashboardMetrics`, `MentorshipMetrics` | Dashboard aggregates |

**Auth flow (current frontend):** Login by selecting user (mock). Backend will support **email + password** (or org SSO) and return **JWT**; frontend will later call `POST /auth/login` with credentials and use token in `Authorization` header. Role comes from token/claims.

---

## 3. High-Level System Architecture

```
                    +------------------+
                    |   React Frontend  |
                    | (existing – no    |
                    |  code changes)    |
                    +--------+---------+
                             |
                             | HTTPS / REST
                             v
                    +------------------+
                    |   API Gateway     |  (Spring Cloud Gateway or single app)
                    |   /api/*          |
                    +--------+---------+
                             |
         +-------------------+-------------------+
         |                   |                   |
         v                   v                   v
+----------------+  +----------------+  +----------------+
|  Auth Service  |  |  Core Service  |  |  Analytics /   |
|  (JWT, RBAC)   |  |  (Mentorship, |  |  Reporting     |
|                |  |   Tasks,       |  |  (optional     |
|                |  |   Feedback,    |  |   separate     |
|                |  |   Programs)    |  |   module)      |
+-------+--------+  +-------+--------+  +--------+-------+
        |                   |                    |
        |                   |                    |
        v                   v                    v
+----------------------------------------------------------------+
|                     Message Bus (Kafka)                         |
|  Topics: user.events, mapping.events, task.events,               |
|          notification.commands, assessment.events, analytics    |
+----------------------------------------------------------------+
        |                   |                    |
        v                   v                    v
+----------------+  +----------------+  +----------------+
|  MySQL         |  |  MySQL         |  |  Cassandra     |
|  (Primary)     |  |  (same or      |  |  (optional:    |
|  Users,        |  |   separate     |  |   events,      |
|  Mappings,     |  |   instance)    |  |   time-series  |
|  Tasks,        |  |                |  |   analytics)   |
|  Feedback,     |  |                |  |                |
|  Programs      |  |                |  |                |
+----------------+  +----------------+  +----------------+
```

**Design choice:** Start with a **single Spring Boot application** (monolith) containing all modules; Kafka and Cassandra can be introduced in later phases. This keeps initial delivery simple and aligns with “modular codebase” NFR.

---

## 4. Technology Choices

| Concern | Choice | Rationale |
|---------|--------|-----------|
| Language / Runtime | Java 17 | Per requirement; LTS, records, sealed types for DTOs. |
| Framework | Spring Boot 3.2+ | REST, security, data, Kafka, validation out of the box. |
| Primary DB | MySQL 8.x | Relational model fits users, mappings, tasks, feedback; ACID for core flows. |
| Secondary DB | Cassandra (optional) | Only if needed for high-write event store or time-series analytics; not required for MVP. |
| Messaging | Apache Kafka | Async notifications (FR16, FR17), audit events, analytics pipeline; optional in Phase 1. |
| Auth | Spring Security + JWT | FR1, FR2; stateless, role-based access. |
| API Style | REST | JSON; matches frontend expectations. |

**Kafka usage (when introduced):**

- **Notification triggers:** On “mentor assigned”, “task overdue”, “assessment due” → produce events; notification worker consumes and creates notifications (and can call email/push later).
- **Audit / analytics:** Task completion, milestone achieved, feedback submitted → events for reporting and predictive engagement (NFR 4.5, talent discovery).
- **Decoupling:** Notification and analytics can be scaled independently.

**MySQL vs Cassandra:**

- **MySQL:** All core entities (users, programs, mappings, tasks, milestones, feedback, assessments, notifications, badges). Single source of truth.
- **Cassandra:** Optional for event log or engagement time-series if volume and query patterns justify it (e.g., “all events for mentee X in last 90 days”). Can be Phase 2+.

---

## 5. Module Breakdown (Backend)

Modules are **packages within one application** (or future microservices). Each maps to SRS and frontend.

| Module | SRS / Frontend | Main Responsibilities |
|--------|----------------|------------------------|
| **auth** | FR1, FR2 | Login, JWT issue/validate, refresh, forgot password, role in token. |
| **user** | User, Mentor, Mentee, profile | User CRUD, profile, role-specific attributes (e.g., mentor specialization, mentee status). |
| **program** | MentorshipProgram | Program CRUD, start/end dates, active flag. |
| **mapping** | FR4, FR5, FR6, MentorMapping | Assign mentor to mentee (manual + optional auto-matching), edit, list; produce “assigned” events for notifications. |
| **task** | FR7–FR10, Task, TaskStatus | Task CRUD, assign to mentee, due dates; mentee updates status (in-progress, completed); mentor views. |
| **milestone** | Milestone, FR7, FR11 | Milestone CRUD, link to program/journey; track achievement date. |
| **learning-journey** | LearningJourney, FR8, FR11, FR12 | Aggregate: mentee + tasks + milestones; compute 30/60/90 progress; progress bars/charts (data only). |
| **feedback** | FR13–FR15, Feedback, Assessment | Mentor creates assessments, submits evaluations; mentee views feedback/scores; store history. |
| **notification** | FR16, FR17, Notification | Create/list/mark read; consume Kafka for triggers; reminders (cron or event-driven). |
| **gamification** | Badge, LeaderboardEntry | Badge rules (e.g., task count, streak); leaderboard computation; points. |
| **talent** | PerformancePortfolio, Artifact, Hireability | Artifact upload/link, outcomes, hireability score, conversion-ready flag; 360° data for reports. |
| **analytics** | Dashboards, heatmaps, predictive risk | Admin/SuperAdmin metrics; engagement heatmap; at-risk prediction (can use Kafka-sourced events). |
| **admin** | SuperAdmin, FR3, admin panel | User management, content/permissions, bulk operations; wraps user/program/mapping. |

---

## 6. Database Design (Logical – MySQL)

Single schema; tables below align with frontend types.

**6.1 Core identity and users**

- **users** – id (UUID), email, password_hash, name, role (enum), avatar_url, department, joined_at, created_at, updated_at, active.
- **mentor_profiles** – user_id (FK), specialization, years_of_experience, bio, rating (optional).
- **mentee_profiles** – user_id (FK), join_date, status (enum: Active, OnLeave, Completed, Graduated, Hired), target_role, program_id (nullable), hireable (boolean).

**6.2 Programs and mapping**

- **mentorship_programs** – id (UUID), name, year, description, start_date, end_date, is_active, created_at.
- **mentor_mentee_mappings** – id (UUID), program_id (FK), mentor_id (FK users), mentee_id (FK users), assigned_by (FK users), assigned_at.

**6.3 Tasks and milestones**

- **tasklists** – id, program_id (optional), name, description (template-level if needed).
- **tasks** – id (UUID), tasklist_id (nullable), title, description, status, priority, due_date, progress (0–100), assigned_to (FK users), created_by (FK), created_at, updated_at, category, estimated_hours.
- **milestones** – id (UUID), program_id or journey_id, name, date, status, description, week_number, is_keystone_event.
- **learning_journeys** – id (UUID), mentee_id (FK), program_id (FK), start_date, version; 30/60/90 progress can be stored or computed.
- **journey_tasks** – learning_journey_id, task_id (link journey to tasks).
- **journey_milestones** – learning_journey_id, milestone_id.

**6.4 Feedback and assessments**

- **feedbacks** – id (UUID), mentor_id, mentee_id, type (enum), title, content, rating, created_at, updated_at; optional action_items (JSON).
- **assessments** – id (UUID), mentee_id, mentor_id, week_number, overall_score, technical_score, behavioral_score, feedback_summary, completed_at.

**6.5 Notifications and gamification**

- **notifications** – id (UUID), user_id, type (enum), title, message, related_id, read, created_at, action_url.
- **badges** – id, type (enum), name, description, icon, rarity.
- **user_badges** – user_id, badge_id, earned_at.
- **leaderboard** – can be materialized view or computed (e.g., from tasks + badges + points table).

**6.6 Talent and artifacts**

- **artifacts** – id (UUID), mentee_id, title, description, file_url, type (enum), uploaded_at, rating.
- **outcome_metrics** – id, mentee_id, name, value, target, trend (e.g., JSON or columns).
- **hireability_scores** – mentee_id, score, conversion_ready, evaluated_at (or part of mentee_profiles).

**6.7 Audit (optional but recommended)**

- **audit_log** – id, user_id, action, entity_type, entity_id, payload (JSON), created_at.

Indexes: user_id, role, program_id, mentor_id, mentee_id, assigned_to, due_date, status, created_at on key tables. Use UUIDs for all primary keys to support distributed and frontend compatibility.

---

## 7. API Design (REST) – Aligned with Frontend

Base path: `/api`. All responses JSON. Pagination where lists are large: `?page=0&size=20&sort=createdAt,desc`.

**7.1 Auth**

- `POST /api/auth/login` – Body: `{ "email", "password" }` → `{ "accessToken", "refreshToken", "expiresIn", "user": { id, name, email, role, ... } }`
- `POST /api/auth/refresh` – Body: `{ "refreshToken" }` → new tokens
- `POST /api/auth/logout` – invalidate refresh token (if stored)
- `POST /api/auth/forgot-password` – `{ "email" }` → trigger reset flow
- `POST /api/auth/reset-password` – `{ "token", "newPassword" }`

**7.2 Users (Admin/SuperAdmin)**

- `GET /api/users` – list (filter by role, program)
- `GET /api/users/{id}` – get user + role profile
- `POST /api/users` – create (with role)
- `PUT /api/users/{id}` – update
- `PATCH /api/users/{id}/deactivate` – soft deactivate

**7.3 Programs**

- `GET /api/programs` – list (optional active only)
- `GET /api/programs/{id}` – one
- `POST /api/programs` – create (Admin)
- `PUT /api/programs/{id}` – update

**7.4 Mentor–mentee mapping**

- `GET /api/programs/{programId}/mappings` – list mappings
- `GET /api/mentors/{mentorId}/mentees` – mentees for mentor
- `GET /api/mentees/{menteeId}/mentor` – assigned mentor
- `POST /api/programs/{programId}/mappings` – Body: `{ "mentorId", "menteeId" }` → create mapping, emit event for FR6
- `PUT /api/mappings/{id}` – change mentor/mentee
- `DELETE /api/mappings/{id}` – remove mapping

**7.5 Tasks**

- `GET /api/mentees/{menteeId}/tasks` – tasks for mentee (mentor/mentee/admin)
- `GET /api/tasks/{id}` – task detail
- `POST /api/tasks` – create (mentor/admin), Body: title, description, assignedTo, dueDate, priority, etc.
- `PUT /api/tasks/{id}` – update
- `PATCH /api/tasks/{id}/status` – Body: `{ "status": "In Progress" | "Completed" | "Blocked" }` (mentee)

**7.6 Milestones**

- `GET /api/programs/{programId}/milestones` – milestones for program
- `GET /api/learning-journeys/{journeyId}/milestones` – milestones for journey
- `POST /api/programs/{programId}/milestones` – create
- `PATCH /api/milestones/{id}/status` – mark achieved

**7.7 Learning journey**

- `GET /api/mentees/{menteeId}/learning-journey` – full LearningJourney (tasks + milestones + 30/60/90 progress)
- `POST /api/learning-journeys` – create journey for mentee (admin)
- `PUT /api/learning-journeys/{id}` – update (e.g., link tasklist)

**7.8 Feedback and assessments**

- `GET /api/mentees/{menteeId}/feedback` – feedback list for mentee
- `POST /api/feedback` – mentor submits feedback
- `GET /api/mentees/{menteeId}/assessments` – assessments for mentee
- `POST /api/assessments` – mentor submits assessment

**7.9 Notifications**

- `GET /api/notifications` – current user’s notifications (unread first)
- `PATCH /api/notifications/{id}/read` – mark read
- `PATCH /api/notifications/read-all` – mark all read

**7.10 Gamification**

- `GET /api/mentees/{menteeId}/badges` – badges earned
- `GET /api/leaderboard` – query params: programId, limit

**7.11 Talent / portfolio**

- `GET /api/mentees/{menteeId}/portfolio` – PerformancePortfolio (artifacts, skills, hireability, outcomes)
- `POST /api/mentees/{menteeId}/artifacts` – upload/link artifact
- `PATCH /api/mentees/{menteeId}/hireability` – set score/conversion-ready (mentor/admin)

**7.12 Analytics and admin dashboards**

- `GET /api/admin/dashboard` – AdminDashboardMetrics (totals, completion rate, at-risk, avg hireability)
- `GET /api/mentors/{mentorId}/dashboard` – MentorshipMetrics
- `GET /api/mentees/{menteeId}/engagement-heatmap` – EngagementHeatmap[]
- `GET /api/admin/at-risk` – PredictiveRisk[] (optional AI/rule-based)

All mutable endpoints must enforce RBAC (Admin/Mentor/Mentee/SuperAdmin) and resource ownership (e.g., mentor only their mentees).

---

## 8. Security and NFRs

- **Authentication:** JWT in `Authorization: Bearer <token>`; short-lived access token, refresh token in httpOnly cookie or body.
- **Authorization:** Method-level `@PreAuthorize` by role and, where needed, “is mentor of this mentee” / “is assigned mentee”.
- **Passwords:** BCrypt; no plain text.
- **HTTPS:** Enforced in production (NFR 4.4).
- **Data:** Encryption at rest (DB/config); no PII in logs.
- **Rate limiting:** Optional on login and public endpoints (e.g., Bucket4j).
- **CORS:** Configure allowed origin (frontend URL).

---

## 9. When to Use Kafka

- **Phase 1 (MVP):** Can be omitted; notifications created synchronously in the same request (e.g., on mapping create, task overdue cron).
- **Phase 2:** Introduce Kafka for:
  - **notification.commands** – “send notification” events (mentor assigned, task due, assessment ready); consumer creates DB notification and can extend to email/push.
  - **task.events** – task completed, status changed → analytics and gamification (badges, leaderboard).
  - **mapping.events** – mentor assigned → notification + audit.
- **Phase 3:** Event sourcing or analytics pipeline (e.g., engagement heatmap, predictive risk) reading from Kafka.

---

## 10. Implementation Phases (Detailed Plan)

**Phase 1 – Foundation (Weeks 1–3)**  
- Project setup: Java 17, Spring Boot 3.x, MySQL, Lombok, MapStruct (optional).  
- **auth:** Login, JWT, refresh, role in token; forgot-password flow.  
- **user:** User entity + Mentor/Mentee profiles; CRUD for Admin.  
- **program:** CRUD mentorship programs.  
- **mapping:** Create/list/update mentor–mentee mappings; in-process “notification” (e.g., create notification row).  
- **RBAC:** Secure all endpoints by role; integration tests.  
- **DB:** Migrations (Flyway/Liquibase) for schema above.  

**Phase 2 – Core learning journey (Weeks 4–5)**  
- **task:** CRUD, assign to mentee, PATCH status; due-date validation.  
- **milestone:** CRUD, link to program/journey.  
- **learning-journey:** Aggregate API for mentee (tasks + milestones + 30/60/90); progress computation.  
- **feedback & assessment:** Create, list, submit; mentee read-only.  

**Phase 3 – Notifications and gamification (Weeks 6–7)**  
- **notification:** List, mark read; cron for “overdue task” and “upcoming milestone” reminders; optional Kafka producer.  
- **gamification:** Badge rules engine, leaderboard query; award badges on task/milestone events.  

**Phase 4 – Talent and analytics (Weeks 8–9)**  
- **talent:** Artifacts, outcomes, hireability score; portfolio API.  
- **analytics:** Admin dashboard metrics, mentor dashboard, engagement heatmap (and optional at-risk).  
- **reporting:** Export CSV/PDF (e.g., intern achievement report).  

**Phase 5 – Hardening and optional scale-out (Weeks 10–12)**  
- Kafka consumers for notifications and analytics.  
- Optional Cassandra for event store/analytics.  
- Performance: indexes, N+1 fix, cache (e.g., Caffeine) for static data.  
- 99.5% uptime: health checks, graceful shutdown.  
- Daily backup procedure and runbooks.  

---

## 11. Project Structure (Backend – Monolith)

```
backend/
├── pom.xml
├── src/main/java/com/company/menteeportal/
│   ├── MenteePortalApplication.java
│   ├── config/           # Security, CORS, Kafka (when added)
│   ├── auth/             # Login, JWT, refresh, forgot-password
│   ├── user/             # User + mentor/mentee profile
│   ├── program/          # Mentorship programs
│   ├── mapping/          # Mentor–mentee mapping
│   ├── task/             # Tasks
│   ├── milestone/        # Milestones
│   ├── learningjourney/  # Journey aggregate
│   ├── feedback/         # Feedback + assessments
│   ├── notification/     # Notifications
│   ├── gamification/     # Badges, leaderboard
│   ├── talent/           # Portfolio, artifacts, hireability
│   ├── analytics/        # Dashboards, heatmap, at-risk
│   ├── admin/            # SuperAdmin aggregates
│   └── common/           # DTOs, exceptions, audit
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   └── db/migration/      # Flyway
└── src/test/
```

Each module: `domain` (entity), `repository`, `service`, `web` (controller), `dto` (request/response matching frontend types).

---

## 12. API Response Shape (Match Frontend)

Ensure response DTOs mirror frontend types so the frontend can replace mocks with `fetch`/axios without UI changes. Examples:

- **User:** `{ id, name, email, role, avatar, department, joinedAt }`
- **Mentor:** User + `specialization, yearsOfExperience, assignedMentees[], rating, bio`
- **Mentee:** User + `mentorId, joinDate, department, status, targetRole, hireable, programId`
- **Task:** `id, title, description, status, priority, dueDate, progress, assignedTo, createdBy, createdAt, category, estimatedHours`
- **LearningJourney:** `id, menteeId, tasks[], milestones[], progress30Days, progress60Days, progress90Days, startDate, version`
- **Notification:** `id, userId, type, title, message, relatedId, read, createdAt, actionUrl`

Use same enums (e.g., `TaskStatus`, `UserRole`) as strings in JSON.

---

## 13. Summary

- **Single Spring Boot app (Java 17)** with modular packages; MySQL as primary store; Kafka and Cassandra introduced when needed for notifications and analytics.
- **REST API** designed to match existing frontend types and pages; no frontend changes required beyond wiring to real APIs.
- **Phased plan:** Auth + users + programs + mapping → tasks + milestones + journey + feedback → notifications + gamification → talent + analytics → Kafka/scale-out.
- **Security:** JWT, RBAC, encryption, HTTPS.
- **SRS coverage:** FR1–FR17 and NFRs (usability, performance, reliability, security, maintainability) addressed through this architecture and phased delivery.

This document is the single source of truth for backend design; implementation can proceed phase by phase with the frontend remaining unchanged.
