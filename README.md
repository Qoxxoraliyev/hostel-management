# Hostel Management System (REST API)

A backend for running student hostels, built with **Spring Boot 4**, **Spring Security (OAuth2 Resource Server + JWT)** and **MySQL**. It covers hostels, floors and rooms, student check-in with room capacity control, monthly fees and payments with **PDF receipts**, furniture inventory, the canteen (mess) and its staff, visitor logs and hostel expenses with monthly and yearly reports.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![Swagger](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger)

---

## Try it in 2 minutes

```bash
git clone https://github.com/Qoxxoraliyev/hostel-management.git
cd hostel-management
docker compose up -d --build
```

Open **Swagger UI: http://localhost:8080/swagger-ui/index.html**

The app starts in demo mode with ready-made accounts and a sample hostel (2 floors, 6 rooms, 5 students, fees, payments, furniture, canteen staff, visitors and expenses):

| Role | Username | Password | Access |
|------|----------|----------|--------|
| **ADMIN** | `admin@demo.com` | `Admin123!` | Full access: create, update, delete, manage users |
| **USER** | `user@demo.com` | `User123!` | Read-only: all `GET` endpoints |

1. In Swagger UI open `POST /api/authenticate`, click **Try it out** and send
   `{"username": "admin@demo.com", "password": "Admin123!", "rememberMe": false}`.
2. Copy `idToken` from the response, click **Authorize** and paste it.
3. Call any endpoint, e.g. `GET /api/hostels/1/statistics` or `GET /api/payments/1/receipt` (downloads a PDF).

Things worth trying:

- Log in as the read-only user and call `POST /api/hostels`: **403 Forbidden** (role-based access control).
- `POST /api/students` into room `1` (room 101), which is already full: **409 Conflict**, the room capacity is enforced.
- `GET /api/fees/overdue`: unpaid fees whose due date has passed.
- `GET /api/hostels/1/expenses/monthly?year=2026&month=12`: expense report.

Demo accounts cannot be deleted, edited or have their password changed, so the demo stays usable for everyone.

## Features

| Module | Endpoints | What it does |
|---|---|---|
| **Authentication** | `/api/authenticate`, `/api/account` | JWT login (HS512), "remember me" tokens, current account, password change and reset |
| **Users & roles** | `/api/admin/users`, `/api/authorities` | Admin creates, edits, lists and deletes users; roles `ROLE_ADMIN`, `ROLE_USER` |
| **Hostels** | `/api/hostels` | CRUD, active hostels, search by name, statistics (students, empty rooms) |
| **Expenses** | `/api/hostels/{id}/expenses` | Add expenses, list them, monthly and yearly totals |
| **Floors** | `/api/floors` | CRUD, room count and rooms with free beds per floor |
| **Rooms** | `/api/rooms` | CRUD, cleaning status (`CLEAN`, `DIRTY`, `IN_PROGRESS`), occupancy and availability (`AVAILABLE`, `FULL`) |
| **Students** | `/api/students` | Check-in to a room with capacity control, CRUD |
| **Fees** | `/api/fees` | Monthly fees, filter by status (`UNPAID`, `PARTIAL`, `PAID`, `OVERDUE`), overdue fees |
| **Payments** | `/api/payments` | Payments by cash, card or online, linked to a fee; **PDF receipt** download |
| **Furniture** | `/api/furniture` | Inventory per room and per hostel, broken items, low-stock report |
| **Mess** | `/api/messes`, `/api/mess-employees` | Canteen with timings and monthly budget, canteen staff with salaries |
| **Visitors** | `/api/visitors` | Visitor log with time in, time out and visited student |

85 operations in total, all documented in Swagger UI.

## Tech stack

- **Java 17**, **Spring Boot 4.0** (Web MVC, Data JPA, Validation, Mail)
- **Spring Security 7**: OAuth2 Resource Server with Nimbus JWT (HS512), BCrypt, method security
- **MySQL 8**, Hibernate / JPA, JPA auditing (created by / modified by)
- **OpenPDF** for payment receipts
- **springdoc-openapi 3**: Swagger UI with Bearer auth
- **JUnit 5** repository and service tests (28 tests)
- **Docker** multi-stage build + **Docker Compose** (app + MySQL with health check)

## Architecture

```
src/main/java/com/hostel/hostel/management
├── config        security, JWT, OpenAPI, Jackson, demo data seeder
├── controller    REST controllers (one per resource)
├── entity        JPA entities: Hostel, Floor, Room, Student, Fee, Payment, Furniture, Mess, ...
├── enums         statuses and payment methods
├── exceptions    AppException + global exception handler (RFC 7807 problem details)
├── repository    Spring Data JPA repositories and JPQL queries
├── security      user details service, auditor, security utils
└── service       interfaces, implementations, DTOs (Java records) and mappers
```

Data model: `Hostel → Floor → Room → Student → Fee → Payment`, plus `Room → Furniture`, `Hostel → Mess → MessEmployee`, `Student → Visitor` and `Hostel → HostelExpenses`.

Errors are returned as problem details with the right status code: `400` invalid input, `401` bad credentials or missing token, `403` not allowed, `404` not found, `409` conflict (room full, record still referenced).

## Run without Docker

Requirements: Java 17 and a MySQL 8 database.

```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/hostel_management?useSSL=false&allowPublicKeyRetrieval=true"
export SPRING_DATASOURCE_USERNAME=hostel_management
export SPRING_DATASOURCE_PASSWORD=your_password
export APP_DEMO_ENABLED=true      # optional: demo accounts and sample data
./mvnw spring-boot:run
```

Run the tests (they use the configured database):

```bash
./mvnw test
```

## Configuration

| Property | Environment variable | Default |
|---|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/hostel_management` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `hostel_management` |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | – |
| `security.jwt.base64-secret` | `JWT_BASE64_SECRET` | dev-only default; set your own (Base64, 64+ bytes) in production |
| `security.jwt.token-validity-seconds` | – | `86400` (24 h) |
| `app.demo.enabled` | `APP_DEMO_ENABLED` | `false` (`true` in Docker Compose) |
| server port (Compose) | `APP_PORT` | `8080` |

Generate a production JWT secret with `openssl rand -base64 64`.

## Author

**Qoxxoraliyev**, Java Backend Developer
GitHub: [@Qoxxoraliyev](https://github.com/Qoxxoraliyev)

Open to freelance work on Spring Boot backends, REST APIs and database design.
