# Task Management System

REST API for managing projects, tasks, labels, comments and file attachments.
Users register, log in with JWT and work only with their own projects and tasks.
Attachments are stored in Dropbox, and an email notification is sent when a task
is assigned to a user.

## Tech stack

- Java 25, Spring Boot 4 (Web MVC, Data JPA, Security, Validation, Mail, Actuator)
- MySQL 8, Liquibase migrations
- JWT authentication (jjwt)
- MapStruct, Lombok
- Dropbox API (file storage)
- Swagger / OpenAPI (springdoc)
- Docker, Docker Compose
- JUnit 5, Mockito, Testcontainers, JaCoCo, Checkstyle
- GitHub Actions (CI)

## Features

- **Auth**: registration and login, JWT bearer token
- **Users**: view and update own profile, change a user's role (admin only)
- **Projects**: CRUD, each project belongs to its owner
- **Tasks**: CRUD inside a project, priority, status, due date, assignee, labels
- **Labels**: CRUD
- **Comments**: add and list comments of a task
- **Attachments**: upload a file to a task (stored in Dropbox) and list task files
- **Notifications**: an email is sent to the assignee when a task is assigned
  (disabled by default)

Only the owner of a project can see and change its tasks, comments and
attachments. Other users get `404 Not Found`.

## Run with Docker (recommended)

Requirements: Docker Desktop.

1. Clone the repository:
   ```
   git clone https://github.com/Ykub17/task-management-app.git
   cd task-management-app
   ```
2. Create the env file and fill in the values:
   ```
   cp .env.sample .env
   ```
3. Start the database and the application:
   ```
   docker compose up --build
   ```
4. Check that the app is running: http://localhost:8080/actuator/health
   should return `{"status":"UP"}`.

Stop everything with `docker compose down`.

## Environment variables

Set them in the `.env` file (it is ignored by git, never commit it).

| Variable | Description |
|---|---|
| `DB_NAME` | database name |
| `DB_USER` | database user (must not be `root`, e.g. `task_user`) |
| `DB_PASSWORD` | database user password |
| `DB_ROOT_PASSWORD` | MySQL root password (for the container) |
| `DB_URL` | JDBC URL for a local run, e.g. `jdbc:mysql://localhost:3306/<DB_NAME>`; Docker Compose overrides it |
| `JWT_SECRET` | secret for signing tokens, at least 32 characters |
| `JWT_EXPIRATION` | token lifetime in milliseconds, e.g. `3600000` |
| `DROPBOX_APP_KEY` | Dropbox app key |
| `DROPBOX_APP_SECRET` | Dropbox app secret |
| `DROPBOX_REFRESH_TOKEN` | Dropbox refresh token |
| `NOTIFICATIONS_ENABLED` | `true` to send emails, `false` by default |
| `MAIL_HOST`, `MAIL_PORT` | SMTP server |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP credentials |
| `MAIL_FROM` | sender address |

## Dropbox setup

1. Create an app at https://www.dropbox.com/developers/apps (scoped access).
2. On the **Permissions** tab enable `files.metadata.write`,
   `files.content.write` and `files.content.read`, then press **Submit**.
3. Copy the app key and app secret from the **Settings** tab.
4. Get a refresh token (offline access): open
   `https://www.dropbox.com/oauth2/authorize?client_id=<APP_KEY>&token_access_type=offline&response_type=code`,
   allow access and copy the code, then exchange it:
   ```
   curl https://api.dropbox.com/oauth2/token \
     -d code=<CODE> -d grant_type=authorization_code \
     -u <APP_KEY>:<APP_SECRET>
   ```
   Put `refresh_token` from the response into `DROPBOX_REFRESH_TOKEN`.

If you change the permissions later, generate a new refresh token.

## Email notifications

Notifications are off by default. To enable them set
`NOTIFICATIONS_ENABLED=true` and fill in the `MAIL_*` variables (any SMTP
server). A failed email never breaks the request, it is only logged.

## API documentation

Swagger UI: http://localhost:8080/swagger-ui/index.html

1. Call `POST /api/auth/register`, then `POST /api/auth/login`.
2. Press **Authorize** in Swagger and paste the token from the login response.

### Endpoints

| Method | URL | Description |
|---|---|---|
| POST | `/api/auth/register` | register |
| POST | `/api/auth/login` | log in, returns a JWT |
| GET | `/users/me` | own profile |
| PUT | `/users/me` | update own profile |
| PUT | `/users/{id}/role` | change user role (admin) |
| POST | `/api/projects` | create a project |
| GET | `/api/projects` | list own projects (pagination) |
| GET | `/api/projects/{id}` | get a project |
| PUT | `/api/projects/{id}` | update a project |
| DELETE | `/api/projects/{id}` | delete a project |
| POST | `/api/tasks` | create a task |
| GET | `/api/tasks?projectId=` | list tasks of a project |
| GET | `/api/tasks/{id}` | get a task |
| PUT | `/api/tasks/{id}` | update a task |
| DELETE | `/api/tasks/{id}` | delete a task |
| POST | `/api/labels` | create a label |
| GET | `/api/labels` | list labels |
| PUT | `/api/labels/{id}` | update a label |
| DELETE | `/api/labels/{id}` | delete a label |
| POST | `/api/comments` | add a comment to a task |
| GET | `/api/comments?taskId=` | list comments of a task |
| POST | `/api/attachments` | upload a file (`multipart/form-data`: `taskId`, `file`) |
| GET | `/api/attachments?taskId=` | list files of a task |

All endpoints except `/api/auth/**`, Swagger and `/actuator/health` require the
header `Authorization: Bearer <token>`.

## Run locally without Docker

Requirements: JDK 25, Maven, MySQL 8.

1. Create a database and fill in `.env` (`DB_URL` should point to your MySQL).
2. Run `mvn spring-boot:run`.

Liquibase creates the tables on startup.

## Tests and code quality

```
mvn clean verify
```

- Unit tests (JUnit 5, Mockito) for services and security, controller tests with MockMvc.
- Integration and repository tests run against a real MySQL in Testcontainers,
  so **Docker must be running**.
- JaCoCo checks that line coverage is at least 60%; the report is in
  `target/site/jacoco/index.html`.
- Checkstyle runs during the build and fails it on style violations.
- GitHub Actions runs the same build on every push and pull request.
