# DevConnect API (Group C — Spring Boot Lab 01)

RESTful backend for managing developer profiles and projects, built with Spring Boot, Spring Data JPA, Hibernate, and PostgreSQL. Both modules use dedicated request/response DTOs to keep persistence entities out of the API contract and prevent recursive JSON serialization.

**Repository:** `https://github.com/sayali-rathod-07/DevConnectGroupC-1`

## Tech Stack

- **Java:** 17 (Maven compiler release target)
- **Framework:** Spring Boot `4.1.2` (Web, Spring Data JPA)
- **ORM / Database:** Hibernate `7.4.13.Final` & PostgreSQL `17`
- **Build Tool:** Maven Wrapper (`./mvnw` / `mvnw.cmd`)
- **Server:** Embedded Apache Tomcat `11.0.27` on port `8080`

## Project Structure

```text
DevConnectGroupC/
└── src/main/
    ├── java/com/devconnect/DevConnect/
    │   ├── DevConnectApplication.java
    │   ├── controller/
    │   │   ├── DeveloperController.java
    │   │   ├── HealthController.java
    │   │   └── ProjectController.java
    │   ├── dto/
    │   │   ├── developer/
    │   │   │   ├── CreateDeveloperRequest.java
    │   │   │   ├── DeveloperResponse.java
    │   │   │   ├── DeveloperSummaryResponse.java
    │   │   │   ├── PatchDeveloperRequest.java
    │   │   │   └── UpdateDeveloperRequest.java
    │   │   └── project/
    │   │       ├── CreateProjectRequest.java
    │   │       ├── PatchProjectRequest.java
    │   │       ├── ProjectResponse.java
    │   │       └── UpdateProjectRequest.java
    │   ├── model/
    │   │   ├── Developer.java
    │   │   ├── Project.java
    │   │   ├── ProjectMember.java
    │   │   ├── ProjectMemberRole.java
    │   │   └── Skill.java
    │   ├── repository/
    │   │   ├── DeveloperRepository.java
    │   │   ├── ProjectRepository.java
    │   │   └── SkillRepository.java
    │   └── service/
    │       ├── DeveloperService.java
    │       ├── ProjectService.java
    │       └── impl/
    │           ├── DeveloperServiceImpl.java
    │           └── ProjectServiceImpl.java
    └── resources/
        ├── application.properties
        └── application-local.properties  (git-ignored)
```

## Local Setup

### 1. Prerequisites
- Java 17 or newer
- PostgreSQL 17 (or a compatible local PostgreSQL instance on port `5432`)

### 2. Create the Database and Role
Connect to PostgreSQL as a superuser and run:

```sql
CREATE DATABASE devconnectc;
CREATE USER <your_db_username> WITH PASSWORD '<your_db_password>';
GRANT ALL PRIVILEGES ON DATABASE devconnectc TO <your_db_username>;
```

If using PostgreSQL 15+, also connect to `devconnectc` (`\c devconnectc`) and grant schema access:

```sql
GRANT ALL ON SCHEMA public TO <your_db_username>;
```

### 3. Configure Local Credentials
`src/main/resources/application.properties` activates the `local` profile (`spring.profiles.active=local`) and keeps credentials out of Git. Create the untracked file **`src/main/resources/application-local.properties`**:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectc
spring.datasource.username=<your_db_username>
spring.datasource.password=<your_db_password>
spring.datasource.driver-class-name=org.postgresql.Driver
```

### 4. Build and Run

```bash
./mvnw compile
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

On startup, Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates or updates the schema tables: `developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_tech_stack`, and `project_members`.

## API Endpoints

Base URL: `http://localhost:8080`

### Health

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Service health check | `200 OK` |

### Developers (`/api/v1/developers`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Fetch a developer by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive search by skill | `200 OK` |
| `POST` | `/api/v1/developers` | Create a new developer profile | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `PUT` | `/api/v1/developers/{id}` | Fully replace a developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partially update provided fields | `200 OK`, `404 Not Found`, `409 Conflict` |

### Projects (`/api/v1/projects`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{projectId}` | Fetch a project by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive search by skill | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by a developer | `200 OK`, `404 Not Found` |
| `POST` | `/api/v1/projects` | Create a project for an existing owner | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PUT` | `/api/v1/projects/{projectId}` | Fully replace a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partially update provided fields | `200 OK`, `404 Not Found`, `409 Conflict` |

## Request Payload Examples

> **Field casing note:** Developer payloads use `githubUrl` (lowercase `h`), while Project payloads use `gitHubUrl` (capital `H`).

### Create Developer (`POST /api/v1/developers`)
Required fields: `name`, `email`, `phoneNumber`, `bio`. Duplicate emails or phone numbers return `409 Conflict`.

```json
{
  "name": "Aarav Kulkarni",
  "email": "aarav@devconnect.dev",
  "phoneNumber": "9876501234",
  "bio": "Backend engineer exploring Spring Boot and PostgreSQL.",
  "city": "Bengaluru",
  "yearsOfExperience": 1.5,
  "githubUrl": "[https://github.com/aarav-kulkarni](https://github.com/aarav-kulkarni)",
  "linkedInUrl": "[https://linkedin.com/in/aarav-kulkarni](https://linkedin.com/in/aarav-kulkarni)",
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

### Create Project (`POST /api/v1/projects`)
Required fields: `projectTitle`, `projectDescription`, `ownerId`. Duplicate titles for the same owner (case-insensitive) return `409 Conflict`; unknown `ownerId` returns `404 Not Found`.

```json
{
  "projectTitle": "DevConnect API",
  "projectDescription": "Developer directory and project showcase built with Spring Boot.",
  "ownerId": 1,
  "skills": ["Java", "Spring Boot", "PostgreSQL"],
  "gitHubUrl": "[https://github.com/sayali-rathod-07/DevConnectGroupC-1](https://github.com/sayali-rathod-07/DevConnectGroupC-1)"
}
```

### Partial Update (`PATCH`)
Only non-null fields are applied (blank values are ignored on required text fields):

```json
{
  "city": "Pune"
}
```

```json
{
  "projectDescription": "Updated description via PATCH."
}
```

## Quick Verification with `curl`

With the server running on port `8080`, verify the core flows:

```bash
curl -i http://localhost:8080/health

curl -i -w "\n" -X POST http://localhost:8080/api/v1/developers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Aarav Kulkarni",
    "email": "aarav@devconnect.dev",
    "phoneNumber": "9876501234",
    "bio": "Backend engineer exploring Spring Boot and PostgreSQL.",
    "city": "Bengaluru",
    "yearsOfExperience": 1.5,
    "githubUrl": "[https://github.com/aarav-kulkarni](https://github.com/aarav-kulkarni)",
    "linkedInUrl": "[https://linkedin.com/in/aarav-kulkarni](https://linkedin.com/in/aarav-kulkarni)",
    "skills": ["Java", "Spring Boot", "PostgreSQL"]
  }'

curl -i -w "\n" "http://localhost:8080/api/v1/developers/search?skill=java"

curl -i -w "\n" -X POST http://localhost:8080/api/v1/projects \
  -H "Content-Type: application/json" \
  -d '{
    "projectTitle": "DevConnect API",
    "projectDescription": "Developer directory and project showcase built with Spring Boot.",
    "ownerId": 1,
    "skills": ["Java", "Spring Boot", "PostgreSQL"],
    "gitHubUrl": "[https://github.com/sayali-rathod-07/DevConnectGroupC-1](https://github.com/sayali-rathod-07/DevConnectGroupC-1)"
  }'

curl -i -w "\n" http://localhost:8080/api/v1/projects/developer/1
```
