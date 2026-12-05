# First Java CRUD – REST API Extension

Course: Team Project – IT (Vistula University)

| | |
|---|---|
| **Student ID** | **72865** |
| GitHub account | [vistula-team-project-72865](https://github.com/vistula-team-project-72865) |
| Partner | student 73586 – [vistula-team-project-73586](https://github.com/vistula-team-project-73586) |
| Starting point | my original First Java CRUD repository: [crude_IT_72865](https://github.com/vistula-team-project-72865/crude_IT_72865) (left unchanged) |

A Spring Boot application that manages **customers** (id, first name, last name, email).
It has two interfaces that work on the **same data**:

- a **graphical interface** (Vaadin) at `http://localhost:8080/`
- a **REST API** (JSON) at `http://localhost:8080/api/...`

A customer added through the REST API appears in the GUI after a refresh, and the other way round,
because both use the same `CustomerRepository` and the same H2 database.

## Architecture

```text
Browser (Vaadin GUI) ──► MainView / CustomerEditor ──┐
                                                     ├──► CustomerRepository (Spring Data JPA) ──► H2 database (in memory)
HTTP client (curl, Postman) ──► CustomerRestController ┘
                              InfoController (/api/info)
                              ApiExceptionHandler (JSON errors: 400, 404)
```

| File (`complete/src/main/java/com/example/crudwithvaadin/`) | Role |
|---|---|
| `Customer.java` | JPA entity = table `customer` (id, first_name, last_name, email) |
| `CustomerRepository.java` | Spring Data repository; SQL is generated from method names |
| `CustomerRestController.java` | REST endpoints for customers |
| `CustomerRequest.java` | JSON body for POST/PUT with validation rules (`@NotBlank`, `@Email`) |
| `CustomerNotFoundException.java` | thrown when an id does not exist → 404 |
| `ApiExceptionHandler.java` | turns exceptions into JSON error responses (400 / 404) |
| `InfoController.java` | `GET /api/info` |
| `MainView.java`, `CustomerEditor.java` | Vaadin GUI (grid + edit form, now with email) |
| `src/main/resources/application.properties` | student ID, app name, version, H2 console |

## Running the application

Requirements: **JDK 21** (Maven is included through the wrapper; the first build downloads dependencies and needs internet access).

```bash
git clone https://github.com/vistula-team-project-72865/First-Java-CRUD-REST.git
cd First-Java-CRUD-REST/complete
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

- GUI: <http://localhost:8080/>
- API: <http://localhost:8080/api/customers>
- H2 console: <http://localhost:8080/h2-console> (the JDBC URL is printed in the startup log)

Run the tests (22 tests, including 13 REST API tests):

```bash
./mvnw test
```

The data is stored in an in-memory H2 database: it is reset on every restart and 5 sample customers are created at startup.

## REST API

All requests and responses use JSON (`Content-Type: application/json`).

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/customers` | all customers | 200 | |
| GET | `/api/customers?name=John` | customers whose **first or last name contains** the text (case-insensitive) | 200 | |
| GET | `/api/customers/{id}` | one customer | 200 | 404 not found, 400 id not a number |
| POST | `/api/customers` | create a customer | **201** + `Location` header | 400 invalid data |
| PUT | `/api/customers/{id}` | update a customer | 200 | 400 invalid data, 404 not found |
| DELETE | `/api/customers/{id}` | delete a customer | **204** (empty body) | 404 not found |
| GET | `/api/info` | student ID, application name and version | 200 | |
| GET | `/api/customers/statistics` | total number of customers + contributor ID (**added by partner through a Pull Request**) | 200 | |

Validation rules for POST/PUT: `firstName` and `lastName` are required (max 100 characters), and `email` is required and must be a valid email address.

## Example requests

Ready-to-run requests for the IntelliJ HTTP Client are in [`complete/api-requests.http`](complete/api-requests.http).

```bash
# Application info
curl http://localhost:8080/api/info
# {"studentId":"72865","applicationName":"First Java CRUD REST","version":"1.0.0"}

# All customers
curl http://localhost:8080/api/customers
# [{"id":1,"firstName":"Jack","lastName":"Bauer","email":"jack.bauer@example.com"}, ...]

# One customer
curl http://localhost:8080/api/customers/1

# Filter by name
curl "http://localhost:8080/api/customers?name=Bauer"
# [{"id":1,"firstName":"Jack","lastName":"Bauer",...},{"id":3,"firstName":"Kim","lastName":"Bauer",...}]

# Create -> 201 Created, Location: /api/customers/6
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Smith","email":"john.smith@example.com"}'

# Update -> 200 OK
curl -X PUT http://localhost:8080/api/customers/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jack","lastName":"Bauer","email":"jack.bauer@ctu.gov"}'

# Delete -> 204 No Content
curl -i -X DELETE http://localhost:8080/api/customers/5

# Error: not found -> 404
curl -i http://localhost:8080/api/customers/999
# {"timestamp":"...","status":404,"error":"Not Found","message":"Customer with id 999 not found"}

# Error: invalid data -> 400
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"","lastName":"Smith","email":"not-an-email"}'
# {"timestamp":"...","status":400,"error":"Bad Request","message":"Validation failed",
#  "fieldErrors":{"firstName":"firstName is required","email":"email must be a valid email address"}}
```

On Windows PowerShell, use `curl.exe` instead of `curl`, or use the `.http` file or Postman.

## Screenshots (`doc/`)

The screenshots below were taken by the [`api-demo.yml`](.github/workflows/api-demo.yml) GitHub Actions workflow.
It starts the real application jar on `localhost:8080`, sends each request, and saves the request and the response.
The full text of every request and response is in [`doc/api-demo-transcript.md`](doc/api-demo-transcript.md).

| What | File |
|---|---|
| Application running (Vaadin GUI with sample data) | [doc/01-app-running.png](doc/01-app-running.png) |
| GET /api/info | [doc/00-info.png](doc/00-info.png) |
| GET all customers + GET by id (200) | [doc/02-get-all.png](doc/02-get-all.png) |
| POST create customer (201 + Location) | [doc/03-post.png](doc/03-post.png) |
| PUT update customer (200) | [doc/04-put.png](doc/04-put.png) |
| DELETE customer (204), then GET returns 404 | [doc/05-delete.png](doc/05-delete.png) |
| Filtering by name | [doc/06-filter.png](doc/06-filter.png) |
| Error responses (404 and 400 with field errors) | [doc/07-error.png](doc/07-error.png) |
| Statistics endpoint (partner's PR #1) | [doc/08-statistics.png](doc/08-statistics.png) |
| Customer created through the API is visible in the GUI | [doc/09-gui-shows-api-data.png](doc/09-gui-shows-api-data.png) |

Screenshots of the original assignment are in [`doc/original-assignment/`](doc/original-assignment/).

## Team collaboration – Pull Requests

- Partner's Pull Request merged into this repository (`GET /api/customers/statistics`, student 73586): https://github.com/vistula-team-project-72865/First-Java-CRUD-REST/pull/1
- My Pull Request merged into my partner's repository (`GET /api/customers/statistics`, student 72865): https://github.com/vistula-team-project-73586/First-Java-CRUD-REST/pull/1

## Continuous integration

- [`continuous-integration-build.yml`](.github/workflows/continuous-integration-build.yml) builds the project and runs all 22 tests on every push and Pull Request.
- [`api-demo.yml`](.github/workflows/api-demo.yml) runs the application and refreshes the screenshots in `doc/`. Run it again from **Actions → Run app and capture API screenshots → Run workflow**, for example after the statistics PR is merged.
