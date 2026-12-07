# Training Institute Course and Batch Management System

A full-stack application for managing courses, trainers, students, batches, enrolments and daily attendance. An Angular interface connects to a Java Spring Boot REST API backed by MySQL.

**Institution:** BMS College of Engineering  
**Department:** Computer Science Engineering (Data Science) Branch  
**Course:** Java Full Stack Development — 26AM3SDL1A  
**Guide:** Prof. Nayana N Kumar

| Team member | Register number |
| --- | --- |
| Podapati Bhargav | 1BM25CD070 |
| Pesala Durga Sai Pranav | 1BM25CD069 |
| Prateek Bansal | 1BM25CD074 |
| Tanveer Singh Sains | 1BM25CD115 |

## Features

- Create, list, search, view and update courses, trainers, students, batches and enrolments; delete records where relationships permit.
- Assign a course and trainer to a batch; display its roster, enrolled count and capacity.
- Enrol or waitlist a student, prevent duplicate active enrolments and reject enrolment into a full batch.
- Record present or absent attendance per day and calculate attendance percentage.
- Validate required fields, email, phone, numeric ranges and batch dates in the form and enforce business rules in the backend.
- Download filtered entity lists as CSV and a batch date range as a calendar (`.ics`) file.
- Navigate using Angular routing and view operational counts on the dashboard.

## Architecture

```mermaid
flowchart LR
    U[Institute staff] --> UI[Angular UI]
    UI -->|HTTP / JSON| API[Spring Boot REST API]
    API --> S[Service and validation]
    S --> R[Spring Data JPA repositories]
    R --> DB[(MySQL)]
    UI --> CSV[CSV download]
    UI --> ICS[Calendar download]
```

```mermaid
erDiagram
    COURSE ||--o{ BATCH : contains
    TRAINER ||--o{ BATCH : teaches
    STUDENT ||--o{ ENROLMENT : makes
    BATCH ||--o{ ENROLMENT : contains
    COURSE {
        bigint id PK
        string courseCode UK
        string title
    }
    TRAINER {
        bigint id PK
        string trainerCode UK
        string fullName
    }
    STUDENT {
        bigint id PK
        string studentCode UK
        string fullName
    }
    BATCH {
        bigint id PK
        bigint course_id FK
        bigint trainer_id FK
        int capacity
    }
    ENROLMENT {
        bigint id PK
        bigint student_id FK
        bigint batch_id FK
        string status
        text attendance
    }
```

Attendance is stored as a JSON array in the enrolment record; the schema has five persistent entities. `Enrolled` records consume capacity; `Waitlisted`, `Withdrawn` and `Completed` do not. Waitlisted records are not automatically promoted. Referenced records cannot be deleted when doing so would break a relationship.

## Technology

| Layer | Technology |
| --- | --- |
| Frontend | Angular 20, TypeScript, HTML, CSS, Bootstrap |
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA |
| Database | MySQL 8 |
| Testing | JUnit / MockMvc, H2 for backend integration tests, Postman and browser checks |

## Run locally

Prerequisites: Java 21, Maven 3.9+, Node.js 20.19+ or a supported newer release, npm and MySQL 8.

1. Start MySQL and create the database using [`database/schema.sql`](database/schema.sql). Optional fictional sample data is in [`database/sample-data.sql`](database/sample-data.sql).
2. Configure the database connection through environment variables and run the backend:

   ```powershell
   cd backend
   $env:DB_URL = 'jdbc:mysql://localhost:3306/training_institute?serverTimezone=UTC'
   $env:DB_USER = 'your_mysql_user'
   $env:DB_PASSWORD = 'your_local_password'
   mvn spring-boot:run
   ```

   Replace the example values locally. Never commit credentials. The API listens on port 8080.
3. In a second terminal:

   ```powershell
   cd frontend
   npm ci
   npm start
   ```

4. Open `http://localhost:4200`. The development proxy forwards `/api` requests to the backend.

## REST API

The resources are `courses`, `trainers`, `students`, `batches`, and `enrolments` under `/api/{resource}`.

| Method | Path | Action |
| --- | --- | --- |
| GET | `/api/{resource}` | List records |
| GET | `/api/{resource}/{id}` | Get one record |
| POST | `/api/{resource}` | Create a record |
| PUT | `/api/{resource}/{id}` | Update a record |
| DELETE | `/api/{resource}/{id}` | Delete when permitted |

Creates return HTTP 201 and permitted deletes return 204; invalid input or business-rule violations return an error response. A batch refers to a course and trainer by object ID; an enrolment similarly refers to a student and batch. Import the [Postman collection](docs/Training-Institute.postman_collection.json) for request examples.

## Testing and evidence

Run `mvn test` in `backend` and `npm run build` in `frontend`. The backend integration test uses H2 and covers the enrolment workflow, capacity and duplicate checks, attendance, validation and dependent deletion. The production build completes with bundle and component CSS budget warnings. The documented browser workflow also used MySQL-backed data; see [test results](docs/TEST-RESULTS.md) and [screenshots](screenshots/).

The [project report PDF](latex-report/main.pdf) includes architecture, database design, testing, screenshots and the evaluation rubric. Its editable LaTeX source and image assets are alongside it in `latex-report/`.

## Deployment

The Angular project includes a Vercel configuration for building the frontend and serving its routes. A functioning hosted application also requires a separately hosted Spring Boot service and MySQL database: configure Vercel to forward `/api/*` requests to that service. No hosted demo is currently configured. The API has no authentication, so it requires an appropriate access-control design before it is exposed publicly; use fictional records for any demonstration.

## Project structure

```text
frontend/       Angular application and proxy configuration
backend/        Spring Boot REST API and integration tests
database/       MySQL schema and optional sample data
docs/           API collection and test documentation
screenshots/    Application, API and database evidence
latex-report/   Report source, assets and compiled PDF
```

## Scope

This is an academic project. Authentication, payment processing, hosted infrastructure and a production security model are not included. Run it on a trusted local development environment; do not expose real personal information or credentials. The calendar download is a local file and does not connect to a calendar provider.
