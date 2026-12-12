# OUSL Student Registry

This project keeps the assessment's three application tiers in the lecturer's Spring Boot project:

1. **Presentation tier:** `src/main/resources/static/index.html` (student management screen)
2. **API tier:** `lk/ousl/studentmanagement/controller/StudentApiController.java`
3. **Business tier:** `lk/ousl/studentmanagement/service/StudentService.java`
4. **Data tier:** `lk/ousl/studentmanagement/entity/Student.java`, `repository/StudentRepository.java`, and the `students` PostgreSQL table
5. **Request/response objects:** `lk/ousl/studentmanagement/dto/`

## API routes

| Method | Route | Purpose |
| --- | --- | --- |
| GET | `/api/students` | List students |
| GET | `/api/students/{id}` | Get one student |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student |
| GET | `/actuator/health` | Application and database health |

Example JSON for `POST /api/students`:

```json
{
  "name": "Ayesha Perera",
  "email": "ayesha@example.com",
  "course": "BSc Software Engineering",
  "yearOfStudy": 2
}
```

## Database settings

Database connection values are read from environment variables and are not committed to source control:

- `DB_HOST` — RDS endpoint hostname
- `DB_PORT` — PostgreSQL port (normally `5432`)
- `DB_NAME` — database name
- `DB_USER` — database user
- `DB_PASSWORD` — database password

The default host, port, database name, and username in `application.yaml` are for local development; `DB_PASSWORD` must be supplied. A private RDS database cannot normally be reached directly from a laptop. Run the application on the EC2 instance whose security group is allowed by the DB security group, or configure a secure tunnel for development. Keep RDS public accessibility disabled.

PowerShell example for setting values in the current terminal before starting:

```powershell
$env:DB_HOST = "<RDS-ENDPOINT>"
$env:DB_PORT = "5432"
$env:DB_NAME = "<DATABASE-NAME>"
$env:DB_USER = "<DATABASE-USER>"
$env:DB_PASSWORD = "<DATABASE-PASSWORD>"
mvn spring-boot:run
```

Then open `http://localhost:8080/` for the UI. Hibernate creates or updates the `students` table (`spring.jpa.hibernate.ddl-auto: update`). Actuator is configured to include database health details for the assessment demonstration.

## Build and run with Docker

Build the multi-stage image from the project root:

```powershell
docker build -t ousl-student-api .
```

On the EC2 host, create a local `.env` file containing the five database variables above, then start the container:

```powershell
docker run -d --name ousl-student-api --env-file .env -p 8080:8080 ousl-student-api
```

The Dockerfile skips Maven test execution while packaging. Run the assessment's build and tests in the CI workflow as a separate stage. The final image runs the application as the unprivileged `appuser` account.
