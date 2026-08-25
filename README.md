# Smart Attendance & Academic Analytics System

A full-stack, production-style academic management system built with
**Spring Boot 3 (Java 17)** on the backend and **React + Vite** on the
frontend, backed by **MySQL**. It manages departments, divisions,
students, subjects, exams, marks, and browser-based QR attendance, and
turns that data into real analytics: attendance trends, five-level
academic performance scoring, and an attendance-vs-marks correlation
study.

This project is designed to be presentable in a **Java Full-Stack /
Data Analyst interview** — it follows a clean layered architecture,
uses DTOs, JWT auth with role-based access control, global exception
handling, and configurable business rules rather than hardcoded values.

---

## 1. Features

- **Admin & Student accounts** with JWT-based authentication and
  BCrypt password hashing (Spring Security, stateless sessions)
- **Department / Division / Subject / Exam** management (full CRUD)
- **Student management** with department/division/year/semester
  filtering
- **Marks entry** with duplicate prevention (student + subject + exam)
  and automatic percentage calculation
- **Browser-based QR attendance** — no external Python app required.
  React accesses the camera directly (`html5-qrcode`), decodes the
  student ID, and posts it to the backend
- **Admin analytics dashboard**: total students, present/absent today,
  attendance %, average marks, at-risk counts, top performers
- **Attendance analytics**: daily / weekly / monthly trends,
  department-wise, division-wise, semester-wise breakdowns, and a
  list of students below the attendance threshold
- **Marks analytics**: subject-wise and exam-wise averages,
  performance-level distribution, top performers and at-risk students
- **Five-level performance model** (Excellent → At Risk) computed
  from configurable attendance + marks thresholds
- **Attendance vs Marks correlation** — scatter chart plus a computed
  Pearson correlation coefficient
- **Student self-service portal**: profile, attendance history,
  marks, personal performance level, and their own QR scanner —
  scoped strictly to their own data via `/api/*/me` endpoints
- Global exception handling with consistent JSON error responses
- Seed data (`CommandLineRunner`) that only runs once, never
  duplicates on restart

---

## 2. Technology Stack

**Backend:** Java 17, Spring Boot 3, Spring Web, Spring Data JPA
(Hibernate), Spring Security, JWT (jjwt), BCrypt, Bean Validation,
Lombok, Maven

**Database:** MySQL (via XAMPP), phpMyAdmin for inspection

**Frontend:** React 18, Vite, Axios, React Router, Recharts,
Tailwind CSS, `html5-qrcode` for browser camera scanning

---

## 3. Project Structure

```
smart-attendance-java/
├── backend/                    Spring Boot API (Maven)
│   ├── pom.xml
│   └── src/main/java/com/smartattendance/
│       ├── config/              Thresholds, DataInitializer
│       ├── controller/          REST controllers
│       ├── dto/                 Request/response DTOs
│       ├── entity/               JPA entities
│       ├── repository/          Spring Data JPA repositories
│       ├── service / service/impl
│       ├── security/            JWT, filters, Spring Security config
│       ├── exception/           Custom exceptions + global handler
│       └── specification/       Dynamic JPA Specifications
│
├── frontend/                   React + Vite app
│   └── src/
│       ├── api/                 Axios instance with JWT interceptor
│       ├── services/            One file per REST resource
│       ├── context/              AuthContext
│       ├── components/          Shared UI (Sidebar, Modal, QrScanner...)
│       ├── charts/               Recharts wrappers
│       ├── layouts/              AdminLayout, StudentLayout
│       └── pages/admin, pages/student
│
├── database/schema.sql          Reference MySQL schema
├── qr/sample/                   How to generate test QR codes
└── README.md
```

**Architecture:**

```
React → Axios → REST API → Spring Boot Controller → Service → Spring Data JPA Repository → MySQL
```

React never talks to MySQL directly.

---

## 4. Setup Instructions

### 4.1 Prerequisites

- JDK 17+
- Maven 3.9+ (or use your IDE's bundled Maven)
- Node.js 18+ and npm
- XAMPP (for MySQL) or any local MySQL 8 server

### 4.2 Start MySQL (XAMPP)

1. Open the XAMPP control panel and start the **MySQL** module.
2. Open phpMyAdmin (`http://localhost/phpmyadmin`) — you don't need to
   create the database manually; the backend creates
   `smart_attendance` automatically on first run
   (`createDatabaseIfNotExist=true`). You can still create it manually
   from `database/schema.sql` if you prefer.

### 4.3 Backend setup

```bash
cd backend
mvn spring-boot:run
```

By default it connects to `jdbc:mysql://localhost:3306/smart_attendance`
with username `root` and an empty password — the standard XAMPP
defaults. Override any of these with environment variables if needed:

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=smart_attendance
export DB_USERNAME=root
export DB_PASSWORD=
export JWT_SECRET=change-this-in-production
```

On first startup, `DataInitializer` seeds:

- 1 admin account
- 5 departments (IT, CSE, ECE, MECH, CIVIL) and 6 divisions
- 3 subjects and 3 exams for IT semester 5
- 5 students (`IT2025001`–`IT2025005`) with ~30 days of attendance
  history and marks for every subject/exam combination

**Sample credentials:**

| Role    | Email                  | Password     |
|---------|-------------------------|---------------|
| Admin   | admin@example.com       | Admin@123     |
| Student | student1@example.com    | Student@123   |

The API runs on `http://localhost:8080`.

### 4.4 Frontend setup

```bash
cd frontend
npm install
npm run dev
```

The app runs on `http://localhost:5173` and proxies `/api/*` requests
to the backend at `http://localhost:8080` (see `vite.config.js`).

### 4.5 Running tests

```bash
cd backend
mvn test
```

---

## 5. How To...

### Add a student (as Admin)

1. Log in as admin → **Students** → **+ Add Student**.
2. Fill in name, email, password, a unique Student ID (e.g.
   `IT2025006`), roll number, department, division, academic year and
   semester.

### Scan QR attendance

1. Generate a QR code whose text payload is a student's `studentId`
   (see `qr/sample/README.md` for a one-line Python snippet).
2. As admin: **Attendance → Open QR Scanner**. As a student:
   **QR Scanner** in their own portal.
3. Point the camera at the code. The backend validates the student,
   checks whether they're already marked present today, and inserts
   the attendance record.

### Add marks (as Admin)

1. **Marks** → select a student from the dropdown → **+ Add Marks**.
2. Choose subject, exam, and enter the marks obtained (validated
   against the exam's max marks). Duplicate student+subject+exam
   combinations are rejected.

### How analytics work

- **Attendance %** = present days ÷ total recorded working days × 100,
  bucketed into Excellent / Good / Warning / Critical bands
  (configurable in `application.properties` under `app.attendance.*`).
- **Five-level performance** combines attendance % and average marks %
  against configurable thresholds (`app.performance.*`) to classify
  each student from *Level 5 - Excellent* to *Level 1 - At Risk*.
- **Attendance vs Marks** computes the Pearson correlation coefficient
  across all students in the selected department to describe how
  strongly attendance and marks move together.

All heavy aggregation (averages, counts, group-bys) happens in the
Spring Boot service layer / JPQL queries — the React frontend only
renders what the API returns.

---

## 6. REST API Overview

| Method | Endpoint                                   | Access        |
|--------|---------------------------------------------|---------------|
| POST   | `/api/auth/login`                          | Public        |
| POST   | `/api/auth/register`                       | Public        |
| GET/POST/PUT/DELETE | `/api/students/**`             | Admin         |
| GET    | `/api/students/me`                         | Student/Admin |
| GET/POST/PUT/DELETE | `/api/departments/**`          | Admin         |
| GET/POST/PUT/DELETE | `/api/divisions/**`            | Admin         |
| GET/POST/PUT/DELETE | `/api/subjects/**`             | Admin         |
| GET/POST/PUT/DELETE | `/api/exams/**`                | Admin         |
| GET/POST/PUT | `/api/marks/**`                       | Admin         |
| GET    | `/api/marks/me`                            | Student/Admin |
| POST   | `/api/attendance/scan`                     | Student/Admin |
| GET    | `/api/attendance/today` , `/history`       | Admin         |
| GET    | `/api/attendance/me`                       | Student/Admin |
| GET    | `/api/analytics/dashboard`                 | Admin         |
| GET    | `/api/analytics/attendance`                | Admin         |
| GET    | `/api/analytics/marks`                     | Admin         |
| GET    | `/api/analytics/performance`               | Admin         |
| GET    | `/api/analytics/attendance-vs-marks`       | Admin         |
| GET    | `/api/analytics/me`                        | Student/Admin |

All responses follow a consistent envelope:

```json
{ "success": true, "message": "...", "data": { ... } }
```

Errors follow:

```json
{ "success": false, "message": "Student not found", "timestamp": "..." }
```

---

## 7. Notes on Design Decisions

- **JWT over sessions** — stateless auth fits a decoupled React/Spring
  Boot deployment and is what most Java full-stack interviews expect.
- **DTOs everywhere** — entities are never serialized directly to the
  client, avoiding lazy-loading leaks and giving each endpoint a
  purpose-built shape.
- **Specification-based filtering** — `StudentSpecification` builds
  dynamic JPA queries for department/division/year/semester filters
  instead of stacking `findByXAndYAndZ` repository methods.
- **Configurable thresholds** — attendance bands and the five-level
  performance model read from `application.properties`
  (`AttendanceThresholds`, `PerformanceThresholds`), so grading policy
  can change without touching code.
- **Self-service `/me` endpoints** — students authenticate with the
  same JWT as admins, but student-facing endpoints resolve the
  student record from the token's email rather than trusting a
  client-supplied ID, so one student can never fetch another's data.

---

## 8. GitHub

```bash
git init
git add .
git commit -m "Initial commit: Smart Attendance & Academic Analytics System"
git branch -M main
git remote add origin <your-repo-url>
git push -u origin main
```

Remember to keep `backend/.gitignore` and `frontend/.gitignore` in
place so `target/`, `node_modules/`, and local `.env` files never get
committed.
