# Health Monitoring Management System (HMMS)
## PHP → Spring Boot Conversion

---

## Project Structure

```
HMMS-SpringBoot/
├── backend/           ← Spring Boot REST API (Maven project)
│   ├── pom.xml
│   ├── hmmsdb_springboot.sql
│   └── src/main/java/com/hmms/
│       ├── HmmsApplication.java
│       ├── config/    ← SecurityConfig, JwtUtil, AdminSetup
│       ├── controller/ ← REST API Controllers
│       ├── filter/    ← JWT Auth Filter
│       ├── model/     ← JPA Entities
│       └── repository/ ← Spring Data Repositories
│
└── frontend/          ← Static HTML (same UI, no PHP)
    ├── index.html
    ├── js/
    │   ├── api.js     ← Shared API utility
    │   └── layout.js  ← Header + Sidebar injector
    ├── user/          ← All user pages (.html)
    └── admin/         ← All admin pages (.html)
```

---

## Tech Stack

| Layer     | Technology                          |
|-----------|--------------------------------------|
| Backend   | Java 17 + Spring Boot 3.2           |
| Security  | Spring Security + JWT (jjwt 0.11.5) |
| Database  | MySQL 8 + JPA/Hibernate             |
| Password  | BCryptPasswordEncoder               |
| Frontend  | HTML + Bootstrap + Vanilla JS fetch |

---

## Setup Instructions

### Step 1 — Database Setup

```sql
-- Open MySQL and run:
source hmmsdb_springboot.sql
```

This creates the `hmmsdb` database with all tables.
Admin is inserted automatically by Spring Boot on first run.

---

### Step 2 — Configure Database in application.properties

Open `backend/src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hmmsdb
spring.datasource.username=root       ← your MySQL username
spring.datasource.password=root       ← your MySQL password
```

---

### Step 3 — Run Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```

Or open in IntelliJ IDEA / Eclipse → Run `HmmsApplication.java`

Backend runs on: **http://localhost:8080**

On first run, it prints:
```
✅ Default admin created: username=admin, password=admin123
```

---

### Step 4 — Open Frontend

The backend also serves the frontend, so simply open **http://localhost:8080/**

Or open the static files directly:

**Option A — Direct file open:**
```
Open: frontend/index.html
```

**Option B — Live Server (VS Code):**
1. Install "Live Server" extension
2. Right-click `index.html` → "Open with Live Server"

---

## 🚀 Deploy Live (Railway — recommended)

The app is a single service: Spring Boot serves both the API (`/api/...`) and
the frontend pages (`/`, `/user/...`, `/admin/...`), built with the `Dockerfile`
at the repo root. It only needs a MySQL database.

1. Sign in at **https://railway.com** with GitHub.
2. **New Project → Deploy from GitHub repo →** pick `HMMS-SpringBoot`.
   Railway detects the `Dockerfile` and builds it.
3. In the same project: **+ New → Database → MySQL**.
4. Open the app service → **Variables** and add:

   | Variable | Value |
   |---|---|
   | `MYSQLHOST` | `${{MySQL.MYSQLHOST}}` |
   | `MYSQLPORT` | `${{MySQL.MYSQLPORT}}` |
   | `MYSQLDATABASE` | `${{MySQL.MYSQLDATABASE}}` |
   | `MYSQLUSER` | `${{MySQL.MYSQLUSER}}` |
   | `MYSQLPASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
   | `JWT_SECRET` | any long random string (40+ characters) |
   | `ADMIN_PASSWORD` | the admin password you want |

5. App service → **Settings → Networking → Generate Domain**.
6. Open the generated URL — the site is live. Admin login: `admin` / your `ADMIN_PASSWORD`.

Tables, the admin account and the default health ranges are created
automatically on first start — no SQL import needed.

### Any other host (Render, VPS, etc.)

Build and run the Docker image, giving it a MySQL database:

```bash
docker build -t hmms .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://HOST:3306/hmmsdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
  -e DB_USERNAME=... -e DB_PASSWORD=... \
  -e JWT_SECRET=... -e ADMIN_PASSWORD=... hmms
```

### Environment variables

| Variable | Default | Purpose |
|---|---|---|
| `PORT` | 8080 | HTTP port |
| `DB_URL` | built from `MYSQLHOST`/`MYSQLPORT`/`MYSQLDATABASE` (localhost:3306/hmmsdb) | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `MYSQLUSER`/`MYSQLPASSWORD`, else root / 1234 | DB login |
| `JWT_SECRET` | built-in dev key | **Set this in production** |
| `ADMIN_PASSWORD` | admin123 | Password for the admin created on first start |
| `SHOW_SQL` | false | Log SQL queries |

---

## Default Login Credentials

| Role  | Username / Email | Password |
|-------|-----------------|----------|
| Admin | admin           | admin123 |
| User  | Register via UI | any      |

---

## API Endpoints Reference

### Auth (Public)
| Method | URL | Description |
|--------|-----|-------------|
| POST | /api/auth/user/login | User login |
| POST | /api/auth/user/register | User register |
| POST | /api/auth/admin/login | Admin login |
| GET | /api/auth/check-email?email=X | Check email availability |
| GET | /api/auth/check-mobile?mobile=X | Check mobile availability |

### User (JWT Required — ROLE_USER)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /api/user/profile | Get profile |
| PUT | /api/user/profile | Update profile |
| PUT | /api/user/change-password | Change password |
| GET | /api/user/members | Get all members |
| POST | /api/user/members | Add member |
| PUT | /api/user/members/{id} | Edit member |
| DELETE | /api/user/members/{id} | Delete member |
| POST | /api/user/bp | Add BP reading |
| GET | /api/user/bp/history/{memberId} | BP history |
| DELETE | /api/user/bp/{id} | Delete BP record |
| GET | /api/user/bp/report?memberId=X&fromDate=Y&toDate=Z | BP date range report |
| POST | /api/user/sugar | Add sugar reading |
| GET | /api/user/sugar/history/{memberId} | Sugar history |
| DELETE | /api/user/sugar/{id} | Delete sugar record |
| GET | /api/user/sugar/report?memberId=X&fromDate=Y&toDate=Z | Sugar report |
| POST | /api/user/temperature | Add temperature |
| GET | /api/user/temperature/history/{memberId} | Temperature history |
| DELETE | /api/user/temperature/{id} | Delete temp record |
| GET | /api/user/temperature/report?memberId=X&fromDate=Y&toDate=Z | Temp report |

### Admin (JWT Required — ROLE_ADMIN)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /api/admin/dashboard/stats | Dashboard stats |
| GET | /api/admin/users | All registered users |
| GET | /api/admin/ranges | All test ranges |
| GET | /api/admin/ranges/{id} | Single range |
| PUT | /api/admin/ranges/{id} | Edit range |
| GET | /api/admin/profile | Admin profile |
| PUT | /api/admin/profile | Update profile |
| PUT | /api/admin/change-password | Change admin password |

---

## What Changed from PHP Version

| PHP | Spring Boot |
|-----|-------------|
| PHP Sessions | JWT token in localStorage |
| MD5 password | BCrypt password encoding |
| PDO + MySQL queries | JPA/Hibernate Repositories |
| PHP includes (header/sidebar) | JS layout injector (layout.js) |
| `$_SESSION['hmmsuid']` | JWT token → extracted userId |
| `.php` file extension | `.html` file extension |
| Server-side HTML render | Client-side fetch + DOM |

---

## Troubleshooting

**CORS error in browser?**
→ Spring Boot has CORS configured for all origins. Make sure backend is running.

**401 Unauthorized?**
→ Token expired or missing. Log out and log in again.

**Database connection failed?**
→ Check MySQL is running + credentials in `application.properties`

**Frontend shows blank / layout broken?**
→ Make sure assets folder is present inside `user/` and `admin/` directories.
