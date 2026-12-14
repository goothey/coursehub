# CourseHub

CPAN-228 Web Application Development. CourseHub is a learning platform where students browse courses across programming, design, business, and math. Instructors and students can add new courses, and the catalogue can be filtered, sorted, and paginated.

## Features (Deliverable 1)
- **Home page** at `/` with links into the app
- **Browse Courses** at `/courses`: filter by category and difficulty, sort by title or price, paginated results
- **Add a Course** at `/courses/new`: validated form with plain-language error messages
- **Course details** at `/courses/{id}`, shown after a course is saved
- **About** at `/about` and **FAQ** at `/faq`
- Sample data: 12 courses loaded from `data.sql` on startup

## Tech stack
- Java 26, Spring Boot 4.1.0
- Spring MVC, Thymeleaf, Spring Data JPA, Bean Validation
- H2 in-memory database (development)
- Bootstrap 5 for styling

## Running the app
Requirements: Java 26 and Maven 3.6.3 or later.

```
mvn spring-boot:run
```

Then open http://localhost:8080. 
## Database
Accounts and courses are saved to a file in the `data` folder, so they stay after you restart the app. To start with a fresh database, stop the app and delete the `data` folder.

H2 console (while the app is running): http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/coursehub`
- User name: `admin`
- Password: `admin`

If you changed these settings after the database was first created, delete the `data` folder and start the app again.

## Running the tests
```
mvn test
```
The validation tests in `CourseValidationTest` check that bad form input is rejected with clear messages, and that valid input is saved and redirected.

## Team contributions
| Team member | Parts built |
|---|---|
| Karan Rana Magar | Deliverable 1: Course entity and repository, sample data, Add Course form and validation, Browse page with filters, sorting and pagination,validation tests, README |
Kurtis Asumadu | Deliverable 1: Home, About and FAQ pages, navbar,

If others worked on the project, add a row for each person and the parts they built. Commit history on GitHub should match this table.

## Accounts and roles (Deliverable 2)
The app creates three test accounts on startup:

| Username | Password | Role | Can do |
|---|---|---|---|
| admin | admin123 | ADMIN | Everything, including the Admin dashboard |
| instructor | instructor123 | INSTRUCTOR | Browse, add courses |
| student | student123 | STUDENT | Browse courses |

New sign-ups through **Register** are Students. A new user can tick **I want to teach** to request instructor access. The request appears under **Instructor Requests** on the Admin dashboard, and an admin can approve or reject it. Only an admin can change a user's role.

Public pages (Home, Browse, About, FAQ, Register, Login) are open to everyone. Adding a course needs an Instructor or Admin login. The Admin dashboard at `/admin` is for Admins only. Passwords are stored as BCrypt hashes.

## Project status
- Deliverable 1 (Front-End & Database Integration): complete
- Deliverable 2 (Security & User Management): complete
- Deliverable 3 (Microservices, REST APIs & DevOps): not yet started


## Connecting to the Grading Service (Deliverable 3)
CourseHub (port 8080) talks to the Grading Service (port 8081) over HTTP using `RestTemplate`. Start the Grading Service first, then CourseHub.

- **Record a grade:** Admin > Grades. The admin picks a course and enters a student, score, and semester. CourseHub sends a POST to the Grading Service.
- **Summary page:** Admin > Grades shows the average score and pass rate for each course, fetched live from the Grading Service.
- **If the Grading Service is offline:** CourseHub shows a warning banner and keeps working. Saving a grade shows a clear message instead of an error page.

The service URL is set in `src/main/resources/application.properties` as `grading.service.url`.
## Running both apps (Deliverable 3)
Ports: CourseHub on 8080, Grading Service on 8081.

1. Grading Service: `cd grading-service` then `mvn spring-boot:run`
2. CourseHub (in a second Terminal window): `mvn spring-boot:run`

Start the Grading Service first. The grades page at /admin/grades shows a warning if it's offline.
## Architecture (Deliverable 3)

CourseHub is the primary application. The Grading Service is a separate Spring Boot microservice. Each has its own H2 database, and they communicate over HTTP/JSON.

    Browser
       |
       v
    CourseHub (port 8080)  --- HTTP via RestTemplate --->  Grading Service (port 8081)
       |                                                        |
       v                                                        v
    H2 database                                             H2 database
    (users, courses)                                        (grades)

**CourseHub (port 8080)**
- Login, roles, and the admin dashboard (Spring Security, Thymeleaf)
- Stores users and courses in its own H2 database
- `GradingServiceClient` uses RestTemplate to call the Grading Service, with 2-second connect and 3-second read timeouts
- `GradingAdminController` serves the Grades page at `/admin/grades`

**Grading Service (port 8081)**
- Stores grades in its own H2 database
- REST API at `/api/grades`: full CRUD, plus `/api/grades/summary`, a custom endpoint that groups grades by course and returns average score and pass rate
- Domain logic: letter grades (A to F) calculated from the score, and a pass mark of 60

**Communication**
- Recording a grade: CourseHub looks up the course title in its own database, then sends a POST to `/api/grades`. The service returns 201 Created.
- Viewing the summary: CourseHub calls `/api/grades/summary` and displays the results in a table.

**Failure handling**
- If the Grading Service is offline or unreachable, CourseHub catches the `RestClientException`, shows a warning banner, and keeps running. Saving a grade shows a clear error message instead of crashing.

**Design notes**
- The two services don't share a database. CourseHub sends the course ID and course title with each grade, so the Grading Service doesn't need to access CourseHub's data.
- The Grading Service's API is open for local testing. Access to the admin pages is protected by CourseHub's login.
