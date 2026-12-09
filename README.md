# Student Management System (Java + MySQL / JDBC)

A clean, production-structured **Student Management System** built with **Java 17**, **JDBC**, and **MySQL 8.0**. Designed to demonstrate relational database modeling (3NF), parameterized CRUD operations, JDBC transactions, SQL views, and analytical queries (`JOIN`, `GROUP BY`, `HAVING`, `ORDER BY`, and aggregate functions).

## Key Features

- **Relational MySQL Schema (3NF)**: `departments`, `students`, `courses`, and `enrollments` with foreign keys, `CHECK` constraints, `ENUM` status, unique composite keys, and indexes.
- **Full Student CRUD**: Add, view (with `INNER JOIN` on departments), search, update, and delete student records using `PreparedStatement` (SQL-injection safe).
- **Course Enrollments & Grading**: Enroll students in courses and record marks inside a **JDBC transaction** with automatic grade calculation.
- **SQL View**: Uses `vw_student_transcript` for clean transcript retrieval.
- **SQL Analytics Dashboard**:
  - **Department Summary**: `LEFT JOIN`, `GROUP BY`, `COUNT(DISTINCT ...)`, `AVG()`, `MAX()`, `ORDER BY`
  - **Top Performers Leaderboard**: Multi-table `INNER JOIN`, `GROUP BY`, `HAVING`, `SUM(credits)`, `AVG(marks)`, `ORDER BY ... DESC LIMIT`
  - **Course Statistics**: `LEFT JOIN`, `GROUP BY`, `COUNT()`, `MIN()`, `MAX()`, `AVG()`

## Database Schema (ER Diagram)

```mermaid
erDiagram
    DEPARTMENTS ||--o{ STUDENTS : "has"
    DEPARTMENTS ||--o{ COURSES : "offers"
    STUDENTS ||--o{ ENROLLMENTS : "enrolls"
    COURSES ||--o{ ENROLLMENTS : "includes"

    DEPARTMENTS {
        int dept_id PK
        varchar dept_code UK
        varchar dept_name UK
        varchar hod_name
    }
    STUDENTS {
        int student_id PK
        varchar roll_number UK
        varchar first_name
        varchar last_name
        varchar email UK
        int dept_id FK
        int enrollment_year
        enum status
    }
    COURSES {
        int course_id PK
        varchar course_code UK
        varchar course_name
        int credits
        int dept_id FK
        int semester
    }
    ENROLLMENTS {
        int enrollment_id PK
        int student_id FK
        int course_id FK
        varchar academic_year
        decimal marks
        varchar grade
    }
```

## Project Structure

```text
student-management-system/
├── pom.xml
├── sql/
│   ├── schema.sql          # Database, tables, constraints, indexes, and view
│   └── seed.sql            # Sample departments, students, courses, enrollments
└── src/
    ├── main/
    │   ├── java/com/sms/
    │   │   ├── Main.java               # Interactive CLI menu
    │   │   ├── config/DBConnection.java
    │   │   ├── dao/
    │   │   │   ├── StudentDAO.java
    │   │   │   ├── EnrollmentDAO.java
    │   │   │   └── AnalyticsDAO.java
    │   │   └── model/
    │   │       ├── Student.java
    │   │       ├── Course.java
    │   │       └── Enrollment.java
    │   └── resources/
    │       └── db.properties
    └── test/
        └── java/com/sms/
            └── EnrollmentDAOTest.java
```

## Setup & Run

### 1. Initialize MySQL Database
Run the schema and seed scripts in MySQL:
```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed.sql
```

### 2. Configure Credentials
Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and update your MySQL username and password:
```properties
db.url=jdbc:mysql://localhost:3306/student_management_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=your_password
```

### 3. Build & Run with Maven
```bash
mvn clean compile
mvn exec:java
```

### 4. Run Unit Tests
```bash
mvn test
```
