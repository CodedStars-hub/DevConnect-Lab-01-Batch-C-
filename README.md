# DevConnect — Spring Boot Lab 01 (Batch C)

Completed **Developer** and **Project** modules for the DevConnect API using Spring Boot, Spring Data JPA, PostgreSQL, and request/response DTOs at the API boundary.

## Group
- **Batch / Group:** Batch C (Starter: `DevConnectGroupC`)

## Setup & Database Configuration

1. **Prerequisites:** Java 17+ (verified on Java 24), Maven Wrapper (`./mvnw`), and PostgreSQL 16+.
2. **Create the local PostgreSQL role and database:**
   ```sql
   CREATE USER devconnect_c WITH PASSWORD 'your_local_password';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```
3. **Configure environment variables** (do not commit passwords to `application.properties`):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/devconnectc
   export DB_USERNAME=devconnect_c
   export DB_PASSWORD=your_local_password
   ```
4. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```
   The server starts on `http://localhost:8080`.

## API Endpoints

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK` / `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of developer | `200 OK` / `404 Not Found` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer | `200 OK` / `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill=...` | Case-insensitive skill search | `200 OK` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201 Created` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{projectId}` | Get project by ID | `200 OK` / `404 Not Found` |
| `PUT` | `/api/v1/projects/{projectId}` | Full update of project | `200 OK` / `404 Not Found` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of project | `200 OK` / `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill=...` | Search by `skills` or `techStack` | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned or joined by developer | `200 OK` / `404 Not Found` |

## DTO Contracts & Update Semantics

- **Server-controlled fields:** `id`, `projectId`, `createdAt`, `updatedAt`, `projectCreatedAt`, and `joinedAt` are managed by the server/JPA lifecycle hooks and are not accepted in request DTOs.
- **Bounded relationships:**
  - `DeveloperResponse` returns `skills` as `List<String>` and `ownedProjectIds` as `List<Long>`.
  - `ProjectResponse` returns `owner` as `DeveloperSummaryResponse` (`id`, `name`, `email`) and `members` as `List<ProjectMemberResponse>` (`developerId`, `developerName`, `developerEmail`, `role`, `joinedAt`).
- **PUT vs. PATCH:**
  - `PUT` (`UpdateDeveloperRequest`, `UpdateProjectRequest`) replaces all mutable fields with the values in the request body.
  - `PATCH` (`PatchDeveloperRequest`, `PatchProjectRequest`) updates only non-null fields. **Omitted or explicit `null` fields in PATCH requests are ignored and leave existing values unchanged.**

### Request/Response Fields
- **Developer (`CreateDeveloperRequest` / `UpdateDeveloperRequest` / `PatchDeveloperRequest`):** `name`, `phoneNumber`, `email`, `bio`, `city`, `skills` (`List<String>`), `yearsOfExperience` (`Double`), `githubUrl`, `linkedInUrl`.
- **Developer (`DeveloperResponse`):** `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `createdAt`, `updatedAt`, `ownedProjectIds`.
- **Project (`CreateProjectRequest` / `UpdateProjectRequest` / `PatchProjectRequest`):** `projectTitle`, `projectDescription`, `skills` (`List<String>`), `techStack` (`List<String>`), `ownerId` (`Long`), `gitHubUrl`, `members` (`List<{ developerId, role }>`).
- **Project (`ProjectResponse`):** `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `owner`, `members`, `gitHubUrl`, `projectCreatedAt`.

## Verification Performed
- Compiled and ran against local PostgreSQL (`devconnectc`) with `./mvnw spring-boot:run`.
- Verified `POST`, `GET` (all, by ID, unknown ID `404`), `PUT`, and `PATCH` (confirming untouched fields remain unchanged) for both `Developer` and `Project`.
- Verified duplicate email/phone (`409 Conflict`), duplicate project title per owner (`409 Conflict`), and unknown owner/developer ID (`404 Not Found`).
- Verified case-insensitive skill search (matching and non-matching) for both modules, and `GET /api/v1/projects/developer/{developerId}` for both owners and members.
- Verified data persistence in PostgreSQL across an application restart.
- Postman collection included at `DevConnect_Lab01_Postman_Collection.json`.
