# DevConnect — Developer & Project Management API

**Group:** C  
**Repository:** https://github.com/pranjal07vk/LabAssignment_1

A RESTful backend application built using Java, Spring Boot, Spring Data JPA and PostgreSQL. It provides APIs to manage developers, skills, projects, project ownership and project memberships.

## Tech Stack

- Java 17
- Spring Boot and Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Jakarta Bean Validation

## Setup Instructions

**Prerequisites:** Java 17+, PostgreSQL and Git.

1. Clone the repository:

   ```bash
   git clone https://github.com/pranjal07vk/LabAssignment_1.git
   cd LabAssignment_1
   ```

2. Create a PostgreSQL database named `devconnectc`.

3. Configure your local database credentials in `src/main/resources/application.properties`:

   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectc
   spring.datasource.username=YOUR_DB_USERNAME
   spring.datasource.password=YOUR_DB_PASSWORD
   spring.jpa.hibernate.ddl-auto=update
   server.port=8080
   ```

4. Build and run:

   ```bash
   ./mvnw clean test
   ./mvnw spring-boot:run
   ```

   The application runs at `http://localhost:8080`.

   Do not commit actual database credentials.

## API Endpoints

### Developer Module — `/api/v1/developers`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/developers` | Create developer |
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get developer by ID |
| GET | `/api/v1/developers/search?skill=Java` | Search by skill |
| PUT | `/api/v1/developers/{id}` | Full update |
| PATCH | `/api/v1/developers/{id}` | Partial update |

### Project Module — `/api/v1/projects`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/projects` | Create project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{projectId}` | Get project by ID |
| GET | `/api/v1/projects/search?skill=Java` | Search by skill |
| GET | `/api/v1/projects/developer/{developerId}` | Get projects owned or joined by a developer |
| PUT | `/api/v1/projects/{projectId}` | Full update |
| PATCH | `/api/v1/projects/{projectId}` | Partial update |

Health endpoints: `GET /health` and `GET /api/v1/status`.

## Request and Response Fields

**Developer request:** `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skillIds`.

**Developer response:** Request fields along with generated `id`, `skillNames`, `createdAt` and `updatedAt`.

**Project request:** `projectTitle`, `projectDescription`, `skills`, `ownerId`, `techStackIds`, `members` and `gitHubUrl`.

Each project member contains `developerId` and `role`.

**Project response:** Project details, generated `projectId` and `projectCreatedAt`, owner ID/name, member details, technology-stack IDs/names and GitHub URL.

## Update Behaviour

- **PUT:** Replaces editable fields. Required fields must be supplied; omitted optional collections are cleared.
- **PATCH:** Updates only supplied, non-null fields. Omitted or null fields remain unchanged. Empty collections clear existing associations.
- IDs and creation timestamps are generated and maintained by the server.

## HTTP Status Codes

- `200` — Successful retrieval or update
- `201` — Resource created
- `400` — Invalid request or related entity ID
- `404` — Resource not found
- `409` — Developer email/phone uniqueness conflict

## Testing and Verification

Developer and Project API endpoints were manually tested using **Postman**.

- [x] Create, retrieve and list developers and projects.
- [x] Search developers and projects by matching and non-matching skills.
- [x] Verify PUT and PATCH updates, including preservation of untouched fields.
- [x] Verify projects by developer ID (owner and member).
- [x] Test unknown IDs, invalid related IDs and duplicate developer details.
- [x] Verify project membership role updates and preservation of `joinedAt`.
- [x] Verify database persistence after application restart.
- [x] Run `./mvnw clean test` successfully.

The automated test suite currently contains one application context-loading test; API behaviour was verified separately through Postman.

## Incomplete Work

No known incomplete Developer or Project API functionality at the time of submission.

