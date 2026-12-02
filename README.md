# SkillForge

SkillForge is a Spring Boot microservices application for authentication, user
profiles, course management, and course enrollment. Services use PostgreSQL for
their own data, Eureka for service discovery, and an API Gateway as the client
entry point.

## Architecture

```mermaid
flowchart LR
    Client --> Gateway[API Gateway :8080]
    Gateway --> Auth[Auth Service :8081]
    Gateway --> Users[User Service :8083]
    Gateway --> Enrollments[Enrollment Service :8084]
    Gateway --> Courses[Course Service :8085]

    Auth --> Users
    Enrollments -->|Validate published course over HTTP| Courses
    Enrollments -->|StudentEnrolledEvent| RabbitMQ[(RabbitMQ)]
    RabbitMQ -->|enrollment.created| Courses

    Discovery[Eureka :8761] --- Auth
    Discovery --- Users
    Discovery --- Enrollments
    Discovery --- Courses
    Discovery --- Gateway

    Auth --> AuthDB[(Auth PostgreSQL DB)]
    Users --> UserDB[(User PostgreSQL DB)]
    Enrollments --> EnrollmentDB[(Enrollment PostgreSQL DB)]
    Courses --> CourseDB[(Course PostgreSQL DB)]
```

Services own their respective data. Course Service does not read the
Enrollment Service database. On successful enrollment, Enrollment Service
publishes an event after its database transaction commits; Course Service
consumes it and increments the course's `enrolledCount`. Course Service tracks
processed event IDs to avoid incrementing twice when RabbitMQ redelivers an
event.

## Services

| Service | Port | Responsibility |
| --- | ---: | --- |
| API Gateway | 8080 | Routes client requests to services registered in Eureka |
| Auth Service | 8081 | Registration, login, and JWT issuance |
| User Service | 8083 | Authenticated user profiles and public profiles |
| Enrollment Service | 8084 | Student enrollments, cancellation, and enrollment status |
| Course Service | 8085 | Course creation, editing, publishing, and listing |
| Service Discovery | 8761 | Eureka service registry |

The gateway routes `/api/v1/auth/**`, `/api/users/**`, `/api/courses/**`, and
`/api/enrollments/**` to the corresponding service.

## Project layout

Each service is an independent Maven project with its own `pom.xml` and Maven
wrapper.

```text
services/
  api-gateway/
  auth-service/
  course-service/
  enrollment-service/
  service-discovery/
  user-service/
```

## Requirements

- Java 25 (Course Service and Enrollment Service target Java 25; the other
  services target Java 21)
- PostgreSQL
- RabbitMQ
- PowerShell on Windows, or a POSIX-compatible shell on macOS/Linux

There is no root Maven reactor or checked-in Docker Compose configuration.
PostgreSQL databases and RabbitMQ must be available before starting the
services.

## Local configuration

Create a separate PostgreSQL database for each service. The Auth Service
database URL is required and can use a name such as `skillforge_auth_db`.
Other services use these defaults unless overridden:

| Service | Default database |
| --- | --- |
| Auth Service | Set `DB_URL` |
| User Service | `skillforge_users` |
| Course Service | `skillforge_course_db` |
| Enrollment Service | `skillforge_enrollment_db` |

Set environment variables in each service's terminal before starting it.
`DB_URL` is shared as a variable name by several services, so make sure it
points to that service's own database rather than exporting one URL for every
service.

| Variable | Used by | Default / notes |
| --- | --- | --- |
| `DB_URL` | Auth, User, Enrollment | Auth requires it. User and Enrollment default to their databases listed above. |
| `DB_USERNAME` | Auth, User, Enrollment | Defaults to `postgres` in User and Enrollment; required by Auth. |
| `DB_PASSWORD` | Auth, User, Course, Enrollment | Required; Course Service uses PostgreSQL user `postgres`. |
| `JWT_SECRET` | Auth, User, Course, Enrollment | Use the same Base64-encoded secret in all services; it must decode to at least 32 bytes. |
| `INTERNAL_JWT_SECRET` | Auth Service | Base64-encoded key for internal service tokens; keep it separate from `JWT_SECRET`. |
| `INTERNAL_JWT_EXPIRATION` | Auth Service | Defaults to `60000` milliseconds. |
| `EUREKA_SERVER_URL` | Auth Service | Defaults to `http://localhost:8761/eureka`. |
| `COURSE_SERVICE_BASE_URL` | Enrollment Service | Defaults to `http://localhost:8085`. |
| `RABBITMQ_HOST` | Course, Enrollment | Defaults to `localhost`. |
| `RABBITMQ_PORT` | Course, Enrollment | Defaults to `5672`. |
| `RABBITMQ_USERNAME` | Course, Enrollment | Defaults to `guest`. |
| `RABBITMQ_PASSWORD` | Course, Enrollment | Defaults to `guest`; use non-default credentials outside local development. |

For example, set the connection variables for Auth Service in its own
PowerShell terminal:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/skillforge_auth_db"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your-local-database-password>"
$env:JWT_SECRET = "<same-base64-secret-for-all-services>"
$env:INTERNAL_JWT_SECRET = "<separate-base64-secret>"
```

Do not commit real passwords or signing secrets. Auth, User, Course, and
Enrollment Services must use the same `JWT_SECRET` to validate user tokens.

Auth, User, and Enrollment Services use Flyway migrations. Course Service uses
Hibernate schema updates (`ddl-auto=update`).

## Start the services

Ensure PostgreSQL and RabbitMQ are running, create the databases, and configure
the required environment variables. Start each service in a separate terminal.
Start Service Discovery first, then the services it registers, and start the
gateway after them.

On Windows PowerShell:

```powershell
cd services\service-discovery
.\mvnw.cmd spring-boot:run
```

Repeat in separate terminals for the following modules, in this order:

```powershell
cd services\user-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd services\course-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd services\enrollment-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd services\auth-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd services\api-gateway
.\mvnw.cmd spring-boot:run
```

Course Service declares the durable enrollment queue when it starts. Start it
before testing enrollments. The Maven wrapper can also be run as `./mvnw
spring-boot:run` from the module directory on macOS/Linux.

## API overview

Use the gateway at `http://localhost:8080`. Protected endpoints require
`Authorization: Bearer <accessToken>`.

### Authentication

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Register a user |
| `POST` | `/api/v1/auth/login` | Log in and receive an access token |

Register with `email`, `password`, `username`, and `displayName`. Optional
fields are `bio` and `avatarUrl`. Login uses `email` and `password`; use the
returned `accessToken` as the bearer token for protected requests.

### User profiles

| Method | Path | Access |
| --- | --- | --- |
| `GET` | `/api/users/me` | Authenticated user |
| `PUT` | `/api/users/me` | Authenticated user |
| `DELETE` | `/api/users/me` | Authenticated user |
| `GET` | `/api/users/public/{id}` | Public |

### Courses

| Method | Path | Access |
| --- | --- | --- |
| `GET` | `/api/courses` | Public; lists published courses |
| `GET` | `/api/courses/{id}` | Public for published courses |
| `GET` | `/api/courses/mine` | Instructor |
| `POST` | `/api/courses` | Instructor |
| `PUT` | `/api/courses/{id}` | Owning instructor |
| `DELETE` | `/api/courses/{id}` | Owning instructor |
| `POST` | `/api/courses/{id}/publish` | Owning instructor |

Create and update requests contain `title`, `description`, and `price`.
Course IDs are UUIDs.

### Enrollments

All enrollment endpoints require a Student JWT.

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/enrollments` | Enroll in a published course |
| `GET` | `/api/enrollments` | List the current student's enrollments |
| `GET` | `/api/enrollments/{id}` | View an enrollment owned by the current student |
| `DELETE` | `/api/enrollments/{id}` | Cancel an enrollment |
| `GET` | `/api/enrollments/check?courseId={courseId}` | Check the current student's enrollment status |

Enrollment requests use a course UUID:

```json
{
  "courseId": "00000000-0000-0000-0000-000000000000"
}
```

Enrollment status is `ACTIVE` or `CANCELLED`. An active duplicate enrollment
is rejected; a previously cancelled enrollment can be reactivated.

### Enrollment event

When Enrollment Service commits a new enrollment or reactivation, it publishes
JSON to the `skillforge.exchange` direct exchange with routing key
`enrollment.created`. Course Service consumes messages from the durable
`course.enrollment.queue`.

The event contract is duplicated in each independent service under
`com.skillforge.contracts.messaging`. It carries UUID event, enrollment, and
course IDs, the student ID, and an `Instant` timestamp.

## Current limitations

- Cancellation events are not implemented yet, so cancelling an enrollment
  does not decrement `enrolledCount`.
- The Outbox Pattern is not implemented. The event is published after the
  database commit, but a process failure between commit and publish can lose
  the notification.
- `enrolledCount` is informational; course capacity enforcement is not
  implemented.