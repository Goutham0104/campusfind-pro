# CampusFind Pro: Architecture, Verification & Quickstart Guide

**CampusFind Pro** is a full-stack, enterprise-grade Campus Lost & Found Platform built from scratch with Java 17+ (running on OpenJDK 25 LTS), Spring Boot 3, Spring Data JPA, Spring Security (JWT), React 19, and Tailwind CSS.

---

## 1. System Architecture & Components

```
campusfind-pro/
├── backend/
│   ├── src/main/java/com/campusfind/
│   │   ├── controller/      # AuthController, ItemController, ClaimController, NotificationController, AdminController, UserController
│   │   ├── dto/             # AuthDto, ItemDto, ClaimDto, NotificationDto, DashboardStatsDto, UserDto
│   │   ├── entity/          # User, Item, Claim, Notification, Role, ItemType, ItemStatus, ClaimStatus
│   │   ├── repository/      # UserRepository, ItemRepository, ClaimRepository, NotificationRepository
│   │   ├── security/        # SecurityConfig, JwtUtils, JwtAuthenticationFilter, CustomUserDetailsService, GlobalExceptionHandler, DataInitializer
│   │   └── service/         # ItemService, ClaimService, NotificationService, MatchingService, UserService, DashboardService, FileStorageService
│   ├── src/main/resources/
│   │   └── application.properties # File-based H2 config (`./data/campusfind_db`), uploads config, JWT secret
│   ├── data/
│   │   ├── campusfind_db.mv.db   # Persistent file database
│   │   └── uploads/             # Safe local storage for item photos & claim proof
│   └── pom.xml
└── frontend/
    ├── src/
    │   ├── components/      # Sidebar, ItemCard, ReportItemModal, ClaimModal, SmartMatchModal, ItemDetailModal, AuthModal, AdminPanel, NotificationsView, MyClaimsView
    │   ├── context/         # AuthContext.jsx (JWT auth state & role persistence)
    │   ├── services/        # api.js (REST client interfacing with Spring Boot backend)
    │   ├── App.jsx          # Hub with Search, Filter pills, Pagination, and Modals
    │   ├── main.jsx
    │   └── index.css        # Tailwind styling with rich dark-mode design system
    ├── vite.config.js       # Proxies `/api` and `/uploads` directly to `http://localhost:8080`
    └── package.json
```

---

## 2. Core Workflows Implemented & Verified

1. **Authentication & Authorization:**
   - Registration with password hashing using `BCryptPasswordEncoder`.
   - Stateless JWT generation with HS256 and claim authorization.
   - Strict role separation (`ROLE_USER` vs `ROLE_ADMIN`).
   - Verified that regular users attempting to access `/api/admin/**` receive `403 Forbidden`.

2. **Item Management:**
   - Create, browse, search, filter, and paginate lost and found reports.
   - Filter by Type (`LOST` / `FOUND`), Category (`Electronics`, `Keys`, `ID Cards`, etc.), and Status (`OPEN`, `CLAIM_PENDING`, `RECOVERED`).
   - Image upload support with file type/size validation and static resource serving.

3. **Deterministic Smart Matching:**
   - Multi-factor heuristic comparison:
     - Exact Category match (+40%)
     - Keyword tokenization & Jaccard similarity (+35%)
     - Location proximity / substring match (+15%)
     - Incident date proximity within 24-48 hours (+10%)
   - Transparent match breakdown displayed to users (e.g. `77.0% Match Score`).
   - Automatic generation of persistent in-app notifications on high-confidence matches.

4. **Claims & Recovery Lifecycle:**
   - Users can file claims with proof description and evidence photos.
   - Moving item status from `OPEN` to `CLAIM_PENDING`.
   - Finder or Admin review:
     - **Approval:** Marks item as `RECOVERED`, approves the claim, notifies claimant, and auto-rejects conflicting pending claims.
     - **Rejection:** Provides reviewer feedback and resets item to `OPEN` if no pending claims remain.

5. **Persistent In-App Notifications:**
   - Real-time alerts with read/unread tracking and `Mark all as read`.

6. **Admin Governance & Live Telemetry:**
   - Real-time database metrics (Total Reports, Lost count, Found count, Recovered count, Pending Claims).
   - Category distribution charts.
   - User account activation/deactivation toggles and role modifications.

---

## 3. Verified Credentials

| Role | Username | Password | Purpose |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` | Campus security administrator with moderation & metric access |
| **Student 1** | `alexj` | `password123` | Alex Johnson (CS Dept) - Owner of Lost MacBook Air |
| **Student 2** | `sarahm` | `password123` | Sarah Miller (Bioengineering) - Finder of Apple Laptop |

---

## 4. Local URLs & Service Status

- **Frontend Application:** [http://localhost:3000](http://localhost:3000)
- **Backend REST API:** [http://localhost:8080](http://localhost:8080)
- **H2 Persistent Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:file:./data/campusfind_db`, User: `sa`, Password: `password`)

---

## 5. Startup Commands

### Backend:
```powershell
cd C:\Users\doddi\.gemini\antigravity-ide\scratch\campusfind-pro\backend
..\maven-tools\bin\mvn.cmd spring-boot:run
```

### Frontend:
```powershell
cd C:\Users\doddi\.gemini\antigravity-ide\scratch\campusfind-pro\frontend
npm run dev -- --host 0.0.0.0 --port 3000
```
