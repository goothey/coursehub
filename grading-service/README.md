# Grading Service

The second Spring Boot microservice for CourseHub (CPAN-228, Deliverable 3). CourseHub manages courses, and this service manages grades. Each service has its own H2 database.

## Ports
| Service | Port |
|---|---|
| CourseHub (primary app) | 8080 |
| Grading Service (this app) | 8081 |

## Running it
Requirements: Java 26 and Maven 3.6.3 or later.

```
mvn spring-boot:run
```

Then open http://localhost:8081/api/grades. The H2 console is at http://localhost:8081/h2-console (JDBC URL `jdbc:h2:file:./data/grading`, user `admin`, password `admin`).

Run the tests with `mvn test`.

## Endpoints
| Method | Path | Purpose | Success status |
|---|---|---|---|
| GET | `/api/grades` | List grades. Optional filters: `courseId`, `semester` | 200 |
| GET | `/api/grades/{id}` | One grade | 200 |
| POST | `/api/grades` | Create a grade | 201 (with `Location`) |
| PUT | `/api/grades/{id}` | Replace a grade | 200 |
| DELETE | `/api/grades/{id}` | Delete a grade | 204 |
| GET | `/api/grades/summary` | Custom endpoint: average score and pass rate per course | 200 |

Errors return JSON. A missing ID returns 404, and invalid input returns 400 with a message for each field.

Example request body for POST and PUT:

```json
{
  "studentName": "Karan Rana",
  "courseId": 1,
  "courseTitle": "Intro to Java Programming",
  "score": 85,
  "semester": "Fall 2026"
}
```

## Domain logic
- **Letter grade:** A for 90 and above, B for 80 to 89, C for 70 to 79, D for 60 to 69, F below 60. Each grade includes its letter grade in the JSON.
- **Passing:** a score of 60 or more.
- **Summary:** groups grades by course and calculates the average score and the pass rate as a percentage.

## Architecture
- `model/Grade`: JPA entity with its own table, generated ID, and `createdAt` timestamp.
- `dto/`: request and response records. `GradeRequest` has validation rules, and `CourseSummary` is the summary row.
- `repository/GradeRepository`: Spring Data JPA, with `Specification` for the optional filters.
- `service/GradeService`: business logic for saving, filtering, and summarizing.
- `controller/GradeController`: REST endpoints.
- `exception/`: a 404 for missing grades and a 400 for invalid input, both returned as JSON.
- `data.sql`: sample grades that load when the database is empty.

The CourseHub app stores `courseId` as a plain number, which matches the course IDs in its own database. The two services don't share a database.
