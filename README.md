# Real-Time Banking Transaction System

Real-Time Banking Transaction System is a full-stack, bank-grade transaction platform with separate admin and user experiences. It uses an Angular + TypeScript frontend, Spring Boot backend, PostgreSQL, Kafka, Redis, Spring Security, JWT authentication, Flyway migrations, and Docker Compose.

The goal of this project is to demonstrate senior backend engineering fundamentals for financial systems: ACID-safe transfers, strong relational data integrity, immutable ledger records, fraud rule evaluation, audit logging, role-based access control, session caching, event publishing, and a frontend that separates pages, layout, route guards, API helpers, shared models, and feature modules.

## Features

- Register/login flow with role selection for `ADMIN` and `USER`.
- First registered account is automatically promoted to `ADMIN`.
- Later registrations are created as `USER` accounts.
- JWT-based authentication with Spring Security.
- Redis-backed active session validation.
- Admin dashboard for users, accounts, fraud alerts, audit logs, and transaction visibility.
- User dashboard for account balances, transaction history, and transfers.
- Money transfers between internal bank accounts.
- ACID transfer execution with row-level pessimistic locking.
- Immutable transaction ledger records for posted, rejected, and review-required transfers.
- Fraud rules for high-value and high-frequency transfers.
- Fraud alert queue for admin review.
- Audit logging for registration, login, account creation, and transfer events.
- Kafka publishing for transaction events.
- PostgreSQL schema managed by Flyway migrations.
- Dockerized backend, frontend, database, broker, cache, and Zookeeper.
- Angular frontend with standalone components, guarded routes, typed services, and reusable layout.

## Screenshots

### Registration

First-time access starts with profile creation. The first registered account becomes the system administrator automatically.

![Registration page with role dropdown and secure access visual](docs/images/register-page.png)

### Admin Dashboard

Admins can monitor total balances, account count, and recent ledger activity from the main dashboard.

![Admin dashboard with balance metrics and latest ledger table](docs/images/admin-dashboard.png)

### Admin Console

The admin console exposes operational views for users, accounts, fraud alerts, and audit logs.

![Admin console showing users table and role status](docs/images/admin-console.png)

### Transfer Screen

Authenticated users can initiate transfers between accounts with a source account, destination account id, amount, and reference.

![Transfer screen with transfer form and available accounts panel](docs/images/transfer-screen.png)

### User Dashboard

Normal users have a focused banking view for balances, account health, and ledger movement.

![User dashboard with balance metrics and ledger table](docs/images/user-dashboard.png)

## User Roles

## Admin

- The first registered profile is assigned `ADMIN`.
- Admins can access the admin console.
- Admins can view all users.
- Admins can create bank accounts for registered users.
- Admins can view all accounts.
- Admins can inspect all transactions.
- Admins can review fraud alerts.
- Admins can resolve fraud alerts.
- Admins can inspect recent audit logs.

## User

- Users can access the user dashboard.
- Users can view their own accounts.
- Users can transfer money from their own account only.
- Users can view their own ledger history.
- Users cannot access admin routes or admin APIs.

## Authentication Flow

Registration accepts full name, email, password, and requested role.

The backend intentionally controls role assignment:

- If no users exist, the registered account becomes `ADMIN`.
- If users already exist, the registered account becomes `USER`.

Login accepts email, password, and selected login role. The selected dropdown role must match the user role stored in the database.

Security flow:

```text
Angular Login/Register
        |
        v
Spring Boot Auth API
        |
        +--> BCrypt password verification
        +--> JWT issued with user role claims
        +--> Redis session marker stored
        |
        v
Angular stores session in localStorage
        |
        v
HTTP interceptor sends Authorization: Bearer <token>
        |
        v
JWT filter validates signature + Redis active session
        |
        v
Role-based controller access
```

Public routes:

```text
POST /api/auth/register
POST /api/auth/login
GET  /actuator/health
```

Protected user routes:

```text
GET  /api/accounts/me
GET  /api/transactions/me
POST /api/transactions/transfer
```

Protected admin routes:

```text
POST  /api/accounts
GET   /api/admin/users
GET   /api/admin/accounts
GET   /api/admin/transactions
GET   /api/admin/fraud-alerts
PATCH /api/admin/fraud-alerts/{id}/resolve
GET   /api/admin/audit-logs
```

## Tech Stack

## Frontend

- Angular 18
- TypeScript
- Angular Router
- Angular Forms
- Angular HTTP Client
- Functional route guards
- Functional HTTP interceptor
- CSS
- Nginx container for serving the built frontend

## Backend

- Java 17
- Spring Boot 3.3
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Data Redis
- Spring Kafka
- PostgreSQL JDBC
- Flyway database migrations
- JWT with `jjwt`
- BCrypt password hashing
- Maven container build

## Infrastructure

- PostgreSQL 16
- Redis 7
- Kafka
- Zookeeper
- Docker
- Docker Compose

## Architecture

```text
Angular + TypeScript Frontend
        |
        |  HTTPS/HTTP API calls with JWT
        v
Spring Boot Banking API
        |
        +-------------------------+
        |                         |
        v                         v
PostgreSQL                  Redis
Users                       Active session markers
Accounts
Ledger transactions
Fraud alerts
Audit logs
        |
        v
Kafka
banking.transaction.events
```

## Transaction Consistency

Money transfers are implemented as a single database transaction.

Transfer safety rules:

- Source and destination accounts must be different.
- Source account must belong to the authenticated user.
- Both accounts must be active.
- Source account must have enough funds.
- Source and destination rows are locked with pessimistic write locks.
- Locks are acquired in sorted UUID order to reduce deadlock risk.
- Balance changes and ledger insertion commit together.
- Rejected transfers are recorded as ledger entries.
- Review-required transfers are still recorded with explicit status.

Transfer flow:

```text
User submits transfer
        |
        v
JWT filter authenticates request
        |
        v
TransactionService opens database transaction
        |
        v
Source and destination accounts are locked
        |
        v
Ownership, account status, and balance are validated
        |
        v
Fraud rules evaluate amount and recent frequency
        |
        +--> BLOCKED: create rejected ledger record
        |
        +--> REVIEW: debit/credit + ledger status REVIEW_REQUIRED
        |
        +--> APPROVED: debit/credit + ledger status POSTED
        |
        v
Kafka transaction event is published
        |
        v
Audit log is written
```

## Fraud Detection Rules

The fraud service applies basic portfolio-grade rules:

- Transfers above `R50,000.00` are blocked.
- Transfers above `R15,000.00` are marked for review.
- More than three recent transfers from the same source account in five minutes are marked for review.

Fraud alerts are stored in PostgreSQL and exposed to admins through the admin console.

## Audit Logging

Audit records are written for important security and money movement events:

- User registration
- User login
- Account creation
- Posted transfer
- Blocked transfer

Audit logs include:

- Actor email
- Action
- Details
- Timestamp

## Kafka Events

The backend publishes transaction events to Kafka after ledger activity.

Topic:

```text
banking.transaction.events
```

Example event shape:

```json
{
  "transactionId": "uuid",
  "sourceAccount": "62000000000",
  "destinationAccount": "62000000001",
  "amount": "250.00",
  "status": "POSTED"
}
```

## Project Structure

```text
REAL-TIME BANKING TRANSACTION SYSTEM/
  backend/
    Dockerfile                                      Container build for Spring Boot API
    pom.xml                                         Maven dependencies
    src/main/java/com/bankgrade/banking/
      BankingApplication.java                       Spring Boot entry point

      config/
        SecurityConfig.java                         CORS, stateless security, role rules, password encoder

      controller/
        AuthController.java                         Register and login APIs
        AccountController.java                      User/admin account APIs
        TransactionController.java                  Transfer and user ledger APIs
        AdminController.java                        Admin users, accounts, fraud, audit, transactions APIs

      domain/
        Account.java                                Bank account entity with balance and optimistic version
        AccountStatus.java                          ACTIVE, FROZEN, CLOSED
        AppUser.java                                User entity with BCrypt password hash and role
        AuditLog.java                               Audit log entity
        FraudAlert.java                             Fraud alert entity
        FraudDecision.java                          APPROVED, REVIEW, BLOCKED
        LedgerTransaction.java                      Immutable ledger transaction entity
        Role.java                                   ADMIN, USER
        TransactionStatus.java                      POSTED, REJECTED, REVIEW_REQUIRED
        TransactionType.java                        TRANSFER

      dto/
        AuthDtos.java                               Login, register, auth response records
        BankingDtos.java                            Account, transfer, ledger, admin response records

      exception/
        ApiException.java                           API exception with HTTP status
        GlobalExceptionHandler.java                 Consistent JSON error responses

      repository/
        AccountRepository.java                      Account lookups and pessimistic lock query
        AuditLogRepository.java                     Recent audit log query
        FraudAlertRepository.java                   Open fraud alert query
        LedgerTransactionRepository.java            Ledger and transfer frequency queries
        UserRepository.java                         User lookup and existence queries

      security/
        BankingUserDetailsService.java              Spring Security user details
        JwtAuthenticationFilter.java                JWT + Redis active session validation
        JwtService.java                             Token creation and parsing

      service/
        AccountService.java                         Account creation and account views
        AdminService.java                           Admin user views
        AuditService.java                           Audit log writer and reader
        AuthService.java                            Registration, login, JWT issuing, Redis session marker
        FraudService.java                           Fraud rules and alert resolution
        TransactionEventPublisher.java              Kafka event publisher
        TransactionService.java                     ACID transfer workflow

    src/main/resources/
      application.yml                               Datasource, Redis, Kafka, JWT, CORS config
      db/migration/
        V1__initial_banking_schema.sql              Flyway schema for users, accounts, ledger, fraud, audit

  frontend/
    Dockerfile                                      Builds Angular app and serves with Nginx
    angular.json                                    Angular project configuration
    nginx.conf                                      Nginx SPA fallback and API proxy
    package.json                                    Angular dependencies and scripts
    tsconfig.json                                   Strict TypeScript configuration
    src/
      index.html                                    HTML entry
      main.ts                                       Angular bootstrap with router and HTTP interceptor
      styles.css                                    Global app styling
      app/
        app.component.ts                            Root router outlet
        app.routes.ts                               Public, protected, and role-protected routes

        core/
          guards/auth.guard.ts                      Auth guard and role guard
          interceptors/auth.interceptor.ts          Bearer token interceptor
          models/banking.models.ts                  Shared frontend domain models
          services/api.service.ts                   Typed HTTP helper
          services/auth.service.ts                  Session state, login, register, logout

        features/
          accounts/accounts.component.ts            User account cards
          admin/admin.component.ts                  Admin console tabs and actions
          auth/login.component.ts                   Login page with role dropdown
          auth/register.component.ts                Registration page with requested role dropdown
          dashboard/dashboard.component.ts          Balance metrics and latest ledger
          ledger/ledger.component.ts                Transaction history table
          transfers/transfer.component.ts           Transfer form and available accounts

        layout/
          shell.component.ts                        Sidebar, topbar, sign out, nested route outlet

  docs/
    images/
      register-page.png                             README screenshot: registration page
      admin-dashboard.png                           README screenshot: admin dashboard
      admin-console.png                             README screenshot: admin console
      transfer-screen.png                           README screenshot: transfer screen
      user-dashboard.png                            README screenshot: user dashboard

  docker-compose.yml                                Full local stack orchestration
  README.md                                         Project documentation
```

## Data Storage

## PostgreSQL

PostgreSQL stores all transactional banking data:

```text
users
  id
  full_name
  email
  password_hash
  role
  enabled
  created_at

accounts
  id
  account_number
  owner_id
  balance
  status
  version
  created_at

ledger_transactions
  id
  source_account_id
  destination_account_id
  amount
  currency
  reference
  type
  status
  created_at

fraud_alerts
  id
  source_account_id
  amount
  decision
  reason
  resolved
  created_at

audit_logs
  id
  actor_email
  action
  details
  created_at
```

## Redis

Redis stores active session markers:

```text
session:{email} -> active
```

The JWT filter validates both the token signature and the Redis session marker.

## Kafka

Kafka receives banking transaction events:

```text
banking.transaction.events
```

This keeps the project ready for downstream consumers such as notifications, risk analytics, reconciliation, or reporting.

## Environment Configuration

Docker Compose provides defaults for local development:

```text
PostgreSQL: postgres:5432
Redis:      redis:6379
Kafka:      kafka:9092
Backend:    backend:8080
Frontend:   frontend:80
```

Important environment variables:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
SPRING_DATA_REDIS_HOST
SPRING_KAFKA_BOOTSTRAP_SERVERS
APP_JWT_SECRET
APP_CORS_ALLOWED_ORIGINS
```

Use a strong rotated `APP_JWT_SECRET` outside local development.

## Run With Docker

Start the full stack:

```powershell
docker compose up --build
```

Run in the background:

```powershell
docker compose up --build -d
```

Open:

```text
Frontend: http://localhost:4200
Backend:  http://localhost:8080
Health:   http://localhost:8080/actuator/health
```

Check containers:

```powershell
docker compose ps
```

View logs:

```powershell
docker compose logs --tail=100 backend
docker compose logs --tail=100 frontend
docker compose logs --tail=100 kafka
```

Stop containers:

```powershell
docker compose down
```

Fresh start with clean volumes:

```powershell
docker compose down -v
docker compose up --build
```

This deletes local PostgreSQL and Redis data.

## Local Frontend Commands

If you want to work on the Angular app outside Docker:

```powershell
cd frontend
cmd /c npm install
cmd /c npm run build
```

PowerShell may block `npm.ps1` depending on your execution policy, so `cmd /c npm ...` is the safer Windows command form.

## Main Pages

```text
/login        Login page with role dropdown
/register     Registration page with requested role dropdown
/dashboard    Metrics and latest ledger
/accounts     User account list
/transfers    Money transfer form
/ledger       User transaction history
/admin        Admin console
```

## API Routes

## Auth

```text
POST /api/auth/register
POST /api/auth/login
```

## Accounts

```text
GET  /api/accounts/me
POST /api/accounts
```

`POST /api/accounts` requires `ADMIN`.

## Transactions

```text
GET  /api/transactions/me
POST /api/transactions/transfer
```

## Admin

```text
GET   /api/admin/users
GET   /api/admin/accounts
GET   /api/admin/transactions
GET   /api/admin/fraud-alerts
PATCH /api/admin/fraud-alerts/{id}/resolve
GET   /api/admin/audit-logs
```

## Verification

The stack was verified with:

```powershell
docker compose up --build -d
docker compose ps
Invoke-WebRequest -UseBasicParsing http://localhost:4200/
Invoke-WebRequest -UseBasicParsing http://localhost:8080/actuator/health
```

Expected result:

- Angular production build succeeds.
- Spring Boot Maven build succeeds.
- PostgreSQL starts and passes health check.
- Flyway applies the banking schema.
- Backend starts on port `8080`.
- Frontend starts on port `4200`.
- Frontend returns `200 OK`.
- Backend health endpoint returns `200 OK`.

## Senior Engineering Signals

- Separate frontend and backend projects.
- Docker Compose reproduces the full local environment.
- PostgreSQL is used for transactional banking data.
- Flyway owns database schema migration.
- Hibernate validates schema instead of silently creating it.
- Transfers run inside a Spring `@Transactional` boundary.
- Account rows are locked before balance mutation.
- Deadlock risk is reduced by deterministic lock ordering.
- Ledger records are persisted for transfer outcomes.
- Fraud rules are separated from transfer orchestration.
- Admin-only APIs are protected by role-based authorization.
- JWTs are checked by a dedicated filter.
- Redis validates active sessions beyond token signature.
- BCrypt protects stored passwords.
- Kafka events decouple transaction activity from future consumers.
- Angular route guards protect authenticated and admin pages.
- Angular HTTP interceptor centralizes JWT header handling.
- Shared frontend TypeScript models mirror API response shapes.

## Notes

This is a portfolio-grade local development system, not a hardened production banking deployment.

Real production deployments should add TLS everywhere, centralized secret management, refresh-token rotation, device/session management, rate limiting, account lockout controls, stronger fraud models, idempotency keys, outbox-based event publishing, distributed tracing, structured logs, metrics dashboards, CI/CD, container image scanning, database backups, disaster recovery, and production-grade Kafka/PostgreSQL/Redis configurations.
