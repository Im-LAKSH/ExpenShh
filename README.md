# ExpenShh — Multi-User Expense & Budget Management App

A full-stack, multi-user personal finance and budget management web application built with **Java 25 LTS**, **Spring Boot 4.0.10**, **Spring Security 7**, **Spring Data JPA / Hibernate 7**, **MySQL 8**, and a zero-build **Vanilla JS / HTML / CSS** frontend served directly from Spring Boot.

---

## Key Features

### Web Application
- **Four Focused Views**: `Overview`, `Transactions`, `Budget & Bills`, `Reports`, and `Account` (with keyboard shortcuts `1`–`5`, `N`, `Q`, `B`, `T`, `/`, `[`, `]`, `?`).
- **Light & Dark Themes**: Warm editorial paper light mode and matte graphite dark mode, synced per user in MySQL with zero-flash initial load.
- **Hand-Drawn Sketchbook Background**: Monochrome pen-and-ink finance doodles (`doodles-light.svg` / `doodles-dark.svg`) with an instant **Hide/Show sketches** toggle.
- **Smart Quick-Add Bar**: Natural-language entry such as `450 coffee food yesterday` or `1200 uber transport 2026-10-15` with live parsed preview.
- **Flexible Budgeting**:
  - **Recurring Monthly Default**: Set once and apply automatically to every month.
  - **Per-Month Overrides**: Override specific months in MySQL (`Override month` / `Reset to default`).
  - **Yearly Budget Tracking**: Live YTD spend vs. annual target and remaining monthly pace.
  - **Carryover (Rollover)**: Optionally roll unspent/overspent balance from the previous month into the current month.
  - **Per-Category Caps**: Optional monthly caps per category synced per user.
- **Recurring Bills**: Save recurring bills/subscriptions in MySQL with automatic **Paid** detection for the active month and one-click **Log** / **Log all due**.
- **Transactions & Bulk Actions**: Filter by `Month`, `All`, or `Date Range`, search, sort, category filter, duplicate row, multi-select bulk export/delete, **CSV Import** (with validation preview), and **CSV Export**.
- **Analytics & Reports**: Interactive 6-month Spending vs. Budget bar chart, 31-day spending heatmap calendar, category share donut chart, and **Print / Save PDF** monthly statement.

### Security & Multi-User Privacy
- **True Per-User Isolation**: Every expense, budget, recurring bill, and user setting is scoped by `user_id` in MySQL. Cross-user ID access returns `404 Not Found` (anti-IDOR and anti-enumeration).
- **BCrypt Password Hashing**: Cost factor 12 salted adaptive hashing; password hashes are never serialized in responses.
- **Database-Backed Opaque Sessions**: 256-bit `SecureRandom` tokens stored **SHA-256 hashed** in `user_sessions` and delivered via `HttpOnly; SameSite=Lax` cookies (`Secure` in `prod`).
- **CSRF Protection**: Spring Security `CookieCsrfTokenRepository` (`XSRF-TOKEN` / `X-XSRF-TOKEN`).
- **Brute-Force Protection**: 5 consecutive failed logins trigger a 15-minute account lockout (`423 Locked`), with dummy BCrypt verification for unknown emails.
- **Strict HTTP Security Headers**: `Content-Security-Policy` (`script-src 'self'`), `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy`, and `Permissions-Policy`.
- **Account & Data Portability**: View active sessions, revoke individual devices, change password (revokes all other sessions), export all personal data (`GET /api/account/export`), and permanently delete your account (`DELETE /api/auth/account`).

---

## Technology Stack

- **Backend**: Java 25 LTS, Spring Boot 4.0.10, Spring Framework 7, Spring Security 7, Spring Web MVC, Spring Data JPA / Hibernate 7, Jackson 3, Jakarta Validation, Lombok
- **Database**: MySQL 8.0 (runtime), H2 in-memory MySQL mode (automated tests)
- **Frontend**: Vanilla HTML5, CSS3, ES6+ JavaScript & inline SVG charts (zero Node/npm build step)
- **Build & Testing**: Maven, JUnit 5, Mockito, MockMvc, Spring Security Test

---

## Project Structure

```text
src/main/java/com/example/expenseapi
├── config/          # OpenApiConfig
├── controller/      # AuthController, ExpenseController, BudgetController,
│                    # SummaryController, UserSettingsController,
│                    # RecurringBillController, AccountExportController
├── dto/             # Request & Response DTOs
├── entity/          # User, UserSession, UserSettings, RecurringBill,
│                    # Expense, Budget, Category
├── exception/       # GlobalExceptionHandler & custom exceptions
├── repository/      # Spring Data JPA repositories (user-scoped)
├── security/        # SecurityConfig, SessionAuthFilter, CsrfCookieFilter,
│                    # CurrentUser, AuthenticatedUser, TokenUtils
└── service/         # AuthService, UserSettingsService, RecurringBillService,
                     # ExpenseServiceImpl, BudgetServiceImpl, SummaryServiceImpl

src/main/resources
├── static/          # index.html, styles.css, app.js, theme-init.js,
│                    # doodles-light.svg, doodles-dark.svg
├── application.properties
└── application-prod.properties
```

---

## Running Locally

### Prerequisites
- **JDK 25 LTS** (Eclipse Adoptium)
- **Maven 3.8+**
- **MySQL 8.0** running on port `3306`

### 1. Configure Database Environment Variables
`DB_USERNAME` and `DB_PASSWORD` are required (no hardcoded credential fallbacks in `application.properties`):
- `DB_URL` *(optional, defaults to `jdbc:mysql://localhost:3306/expense_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)*
- `DB_USERNAME` *(required)*
- `DB_PASSWORD` *(required)*

### 2. Run Automated Tests
```bash
mvn test
```
Includes **19 unit and integration tests** (service logic, controller endpoints, authentication, CSRF, brute-force lockout, cross-user isolation, session revocation, and account deletion).

### 3. Run the Application
```bash
mvn spring-boot:run
```
Open **http://localhost:8080/** in your browser and create an account.

---

## Deploying Online (Docker / Railway / Render)

Because this app runs a Spring Boot server + MySQL database, static hosts like GitHub Pages or Vercel cannot run the backend. Deploy cleanly using the included `Dockerfile`:

1. Push this repository to GitHub.
2. Create a **MySQL** database + **Web Service** from your GitHub repo on **Railway**, **Render**, or **Koyeb**.
3. Set environment variables:
   - `SPRING_PROFILES_ACTIVE=prod` *(disables Swagger UI & SQL logs, enables `Secure` cookies)*
   - `DB_URL=jdbc:mysql://<host>:<port>/<db>?useSSL=true&serverTimezone=UTC`
   - `DB_USERNAME=<user>`
   - `DB_PASSWORD=<password>`
