# CampusFind Pro

A full-stack campus Lost-and-Found management platform built with **React 19 + Vite + Tailwind CSS** and **Spring Boot 3.3.4 + Java 17/21 + PostgreSQL + Supabase Storage**.

- **Live Application:** https://campusfind-pro.vercel.app/
- **Backend API:** https://campusfind-pro-backend.onrender.com
- **GitHub Repository:** https://github.com/Goutham0104/campusfind-pro

---

## Table of Contents

- [Overview & Problem Statement](#overview--problem-statement)
- [Key Features](#key-features)
- [Screenshots](#screenshots)
- [System Architecture](#system-architecture)
- [Technology Stack](#technology-stack)
- [Repository Structure](#repository-structure)
- [Application Workflow](#application-workflow)
- [Local Development Setup](#local-development-setup)
- [Environment Configuration](#environment-configuration)
- [Database & Flyway Migrations](#database--flyway-migrations)
- [API Overview](#api-overview)
- [Security Practices](#security-practices)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)
- [Author & Acknowledgements](#author--acknowledgements)

---

## Overview & Problem Statement

Campus lost-and-found processes often rely on ad-hoc social media posts or unverified physical drop-offs, leading to unclaimed items, duplicate claims, and lack of custody accountability. **CampusFind Pro** provides a centralized platform where students can report lost/found items, receive automated match suggestions, and submit ownership claims, while campus administrators verify physical intake, review claim evidence, and record handover custody logs.

---

## Key Features

- **Student Registration & Admin Approval:** Public registration creates accounts in `PENDING_APPROVAL` state without issuing a JWT; administrators approve or reject accounts before login is permitted.
- **JWT Authentication & Role-Based Authorization:** Stateless JWT authentication with `BCrypt` password hashing, `ROLE_USER` and `ROLE_ADMIN` enforcement, and per-request account status validation.
- **Lost & Found Reporting:** Report lost or found items with category, location, incident date, description, and optional image upload.
- **Search, Filters & Pagination:** Filter items by type (`LOST`/`FOUND`), category, status, and keyword search with paginated results.
- **Smart Matching:** Automated matching between lost and found reports with match-alert notifications.
- **Item Image Uploads & Private Claim Evidence:** Public item images are stored separately from private claim ownership evidence; evidence is accessible only to the claim owner and `ROLE_ADMIN`.
- **Physical Intake, Custody & Recovery:** Administrators log physical receipt (`IN_STORAGE`), review competing claims, and confirm physical handover (`HANDED_OVER` → `RECOVERED`) with pessimistic database locking.
- **Notifications:** In-app notifications for match alerts and claim status updates.

---

## Screenshots

> Screenshots are not yet included in the repository. Add captures under `docs/screenshots/` for:
> - Student Dashboard & Item Search
> - Smart Match Modal
> - Claim Submission & Evidence Upload
> - Admin Console (Pending Registrations, Physical Intake, Claim Review, Handover)

---

## System Architecture

```mermaid
flowchart LR
    U["Students & Admins (Browser)"] -->|HTTPS| FE["Vercel (React 19 + Vite 8)"]
    FE -->|HTTPS REST + JWT| BE["Render Docker Web Service (Spring Boot 3.3.4)"]
    BE -->|TLS / JDBC + Flyway| DB["Neon PostgreSQL"]
    BE -->|HTTPS REST + apikey| SB["Supabase Storage (Public & Private Buckets)"]
```

---

## Technology Stack

- **Frontend:** React 19, Vite 8, Tailwind CSS 4, Lucide React
- **Backend:** Java 17 (compiled) / Java 21 LTS (Docker runtime), Spring Boot 3.3.4, Spring Security, Spring Data JPA, Hibernate 6, Flyway, Maven
- **Database:** H2 (local file/in-memory development), Neon PostgreSQL (production)
- **Storage:** Local filesystem (`!prod`), Supabase Storage Free Plan (`prod`: public `campusfind-items` + private `campusfind-evidence`)
- **Deployment:** Vercel (frontend), Render (backend Docker), Neon (PostgreSQL), Supabase (object storage)

---

## Repository Structure

```text
campusfind-pro/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/campusfind/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       ├── main/resources/
│       │   ├── application.properties
│       │   ├── application-prod.properties
│       │   └── db/migration/
│       │       ├── V1__init_schema.sql
│       │       ├── V2__add_account_status.sql
│       │       └── V3__fix_notifications_recipient_id.sql
│       └── test/java/com/campusfind/
├── frontend/
│   ├── package.json
│   ├── vercel.json
│   ├── vite.config.js
│   └── src/
│       ├── components/
│       ├── context/
│       └── services/
├── render.yaml
└── README.md
```

---

## Application Workflow

```mermaid
flowchart LR
    A["Lost / Found Report"] --> B["Smart Match"]
    B --> C["Admin Physical Intake (IN_STORAGE)"]
    C --> D["Student Claim + Evidence"]
    D --> E["Admin Claim Review"]
    E -->|Approved| F["Physical Handover (HANDED_OVER)"]
    F --> G["Item RECOVERED"]
    E -->|Rejected| H["Claim REJECTED (Reason Recorded)"]
```

---

## Local Development Setup

### Prerequisites
- Java 17+ (Java 21 LTS recommended)
- Node.js 18+ and npm
- Maven (or `maven-tools/bin/mvn.cmd` if present locally)

### 1. Backend (H2 Local Mode)
Create `backend/src/main/resources/application-local.properties` (excluded from Git):
```properties
campusfind.jwt.secret=<your-local-64-char-hex-secret>
```

Start the backend:
```powershell
cd backend
mvn spring-boot:run
```
The backend runs on `http://localhost:8080`.

### 2. Frontend
```powershell
cd frontend
npm install
npm run dev
```
The frontend runs on `http://localhost:5173` and proxies `/api` requests to `http://localhost:8080`.

---

## Environment Configuration

### Backend (`prod` profile)
- `SPRING_PROFILES_ACTIVE=prod`
- `DB_URL` (`jdbc:postgresql://<host>:5432/<db>?sslmode=require&channel_binding=require`)
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `CORS_ALLOWED_ORIGINS`
- `SUPABASE_URL`
- `SUPABASE_SERVICE_ROLE_KEY` (backend-only `sb_secret_...` key)
- `SUPABASE_PUBLIC_BUCKET` (default: `campusfind-items`)
- `SUPABASE_PRIVATE_BUCKET` (default: `campusfind-evidence`)

### Frontend (Vercel)
- `VITE_API_BASE_URL` (e.g., `https://campusfind-pro-backend.onrender.com`)

---

## Database & Flyway Migrations

- **Local Development:** Uses file-based H2 (`spring.flyway.enabled=false`, `ddl-auto=update`).
- **Production (Neon PostgreSQL):** Uses Flyway (`ddl-auto=validate`):
  - `V1__init_schema.sql`: Initial `users`, `items`, `claims`, and `notifications` tables.
  - `V2__add_account_status.sql`: Adds `account_status`, `reviewed_by`, and `reviewed_at` to `users`.
  - `V3__fix_notifications_recipient_id.sql`: Aligns `notifications.recipient_id` (`BIGINT NOT NULL REFERENCES users(id)`).

---

## API Overview

- **Auth (`/api/auth`):** `POST /register`, `POST /login`
- **Items (`/api/items`):** `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `PUT /{id}/receive` (`ADMIN`), `DELETE /{id}`, `GET /my-items`, `GET /{id}/matches`
- **Claims (`/api/claims`):** `POST /`, `GET /my-claims`, `GET /item/{itemId}`, `PUT /{id}/review` (`ADMIN`), `PUT /{id}/handover` (`ADMIN`), `GET /{id}/evidence` (owner or `ADMIN`)
- **Admin (`/api/admin`):** `GET /stats`, `GET /users`, `GET /users/pending`, `PATCH /users/{id}/approve`, `PATCH /users/{id}/reject`, `PATCH /users/{id}/toggle-status`, `PATCH /users/{id}/role`, `GET /claims`
- **Notifications (`/api/notifications`):** User notification listing and read-status updates
- **Users (`/api/users`):** Authenticated user profile endpoints

---

## Security Practices

- Passwords hashed with `BCryptPasswordEncoder`.
- Stateless JWT validation with per-request `accountStatus` (`APPROVED`) and `active` checks.
- Pessimistic write locking (`LockModeType.PESSIMISTIC_WRITE`) on `Item` during claim creation, approval, and handover.
- File upload validation for content type, extension allowlist, size (10 MB max), and image magic bytes.
- Legacy `/uploads/evidence/**` static route denied (`denyAll()`); private evidence served only via `GET /api/claims/{id}/evidence`.
- H2 console disabled in production (`spring.h2.console.enabled=false`).

---

## Testing

Run the backend test suite:
```powershell
cd backend
mvn test
```

Build the frontend for production:
```powershell
cd frontend
npm run build
```

> Note: `NeonMigrationValidationTest` and `SupabaseStorageIntegrationTest` are gated by environment variables (`RUN_NEON_TEST=true` and `RUN_SUPABASE_TEST=true`) and are skipped during standard offline test runs.

---

## Troubleshooting

- **`403 Forbidden` on backend root `/`:** Expected behavior. The backend is an API-only service and `/` is not a public route; use `/api/items?size=1` for health checks.
- **`DB_URL` connection errors in production:** Ensure `DB_URL` starts with `jdbc:postgresql://` and does not embed `username:password@` in the URL.

---

## Contributing

1. Fork the repository and create a feature branch from `main`.
2. Ensure backend tests (`mvn test`) and frontend build (`npm run build`) pass.
3. Never commit `.env` files, `application-local.properties`, database files, or credentials.
4. Open a pull request with a clear description of your changes.

---

## License

No open-source license has been added to this repository yet.

---

## Author & Acknowledgements

Developed by **Goutham** ([Goutham0104](https://github.com/Goutham0104)).
