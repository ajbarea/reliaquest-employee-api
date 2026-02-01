# Employee API

A REST API that proxies employee data from a mock server, handling rate limiting with exponential backoff.

## Quick Start

```bash
# Terminal 1: Start mock server
./gradlew server:bootRun

# Terminal 2: Start API server
./gradlew api:bootRun

# Terminal 3: Run tests
./gradlew api:test
```

Requires Java 17.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/employee` | Get all employees |
| `GET` | `/api/v1/employee/search/{name}` | Search by name (case-insensitive) |
| `GET` | `/api/v1/employee/{id}` | Get employee by ID |
| `GET` | `/api/v1/employee/highestSalary` | Get highest salary |
| `GET` | `/api/v1/employee/topTenHighestEarningEmployeeNames` | Get top 10 earner names |
| `POST` | `/api/v1/employee` | Create employee |
| `DELETE` | `/api/v1/employee/{id}` | Delete employee by ID |

### Create Employee (POST)

```bash
curl -X POST http://localhost:8111/api/v1/employee \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","salary":75000,"age":30,"title":"Engineer"}'
```

| Field | Validation |
|-------|------------|
| `name` | Required, not blank |
| `salary` | Required, positive integer |
| `age` | Required, 16-75 |
| `title` | Required, not blank |

## Project Structure

```
api/src/main/java/com/reliaquest/api/
├── controller/
│   ├── IEmployeeController.java    # Interface (provided)
│   └── EmployeeController.java     # Implementation
├── service/
│   └── EmployeeService.java        # Business logic
├── client/
│   └── MockServerClient.java       # HTTP client with retry
├── model/
│   ├── Employee.java               # Entity
│   └── CreateEmployeeInput.java    # Input DTO
├── exception/
│   ├── EmployeeNotFoundException.java
│   ├── RateLimitExceededException.java
│   └── GlobalExceptionHandler.java
└── config/
    └── RestClientConfig.java
```

## Testing

Unit tests in `EmployeeServiceTest`, integration tests in `EmployeeControllerTest`.

```bash
./gradlew api:test
```

## Implementation Notes

- **Rate Limiting**: Mock server randomly returns 429. Client retries with exponential backoff + jitter.
- **DELETE Workaround**: Mock server requires `name` in body, but API accepts `id` in path. Solution: fetch by ID first, then delete by name.
- **JSON Mapping**: `@JsonAlias` maps `employee_name` → `name`, etc.

---

<details>
<summary><strong>Original Challenge Instructions</strong></summary>

```markdown
# ReliaQuest Coding Challenge

#### In this assessment you will be tasked with filling out the functionality of different methods that will be listed further down.

These methods will require some level of API interactions with Mock Employee API at http://localhost:8112/api/v1/employee.

Please keep the following in mind when doing this assessment:
* clean coding practices
* test driven development
* logging
* scalability

See the section **How to Run Mock Employee API** for further instruction on starting the Mock Employee API.

### Endpoints to implement (API module)

_See `com.reliaquest.api.controller.IEmployeeController` for details._

getAllEmployees()

    output - list of employees
    description - this should return all employees

getEmployeesByNameSearch(...)

    path input - name fragment
    output - list of employees
    description - this should return all employees whose name contains or matches the string input provided

getEmployeeById(...)

    path input - employee ID
    output - employee
    description - this should return a single employee

getHighestSalaryOfEmployees()

    output - integer of the highest salary
    description - this should return a single integer indicating the highest salary of amongst all employees

getTop10HighestEarningEmployeeNames()

    output - list of employees
    description - this should return a list of the top 10 employees based off of their salaries

createEmployee(...)

    body input - attributes necessary to create an employee
    output - employee
    description - this should return a single employee, if created, otherwise error

deleteEmployeeById(...)

    path input - employee ID
    output - name of the employee
    description - this should delete the employee with specified id given, otherwise error

### Endpoints from Mock Employee API (Server module)

    request:
        method: GET
        full route: http://localhost:8112/api/v1/employee
    response:
        {
            "data": [
                {
                    "id": "4a3a170b-22cd-4ac2-aad1-9bb5b34a1507",
                    "employee_name": "Tiger Nixon",
                    "employee_salary": 320800,
                    "employee_age": 61,
                    "employee_title": "Vice Chair Executive Principal of Chief Operations Implementation Specialist",
                    "employee_email": "tnixon@company.com",
                },
                ....
            ],
            "status": "Successfully processed request."
        }
---
    request:
        method: GET
        path:
            id (String)
        full route: http://localhost:8112/api/v1/employee/{id}
        note: 404-Not Found, if entity is unrecognizable
    response:
        {
            "data": {
                "id": "5255f1a5-f9f7-4be5-829a-134bde088d17",
                "employee_name": "Bill Bob",
                "employee_salary": 89750,
                "employee_age": 24,
                "employee_title": "Documentation Engineer",
                "employee_email": "billBob@company.com",
            },
            "status": ....
        }
---
    request:
        method: POST
        body:
            name (String | not blank),
            salary (Integer | greater than zero),
            age (Integer | min = 16, max = 75),
            title (String | not blank)
        full route: http://localhost:8112/api/v1/employee
    response:
        {
            "data": {
                "id": "d005f39a-beb8-4390-afec-fd54e91d94ee",
                "employee_name": "Jill Jenkins",
                "employee_salary": 139082,
                "employee_age": 48,
                "employee_title": "Financial Advisor",
                "employee_email": "jillj@company.com",
            },
            "status": ....
        }
---
    request:
        method: DELETE
        body:
            name (String | not blank)
        full route: http://localhost:8112/api/v1/employee/{name}
    response:
        {
            "data": true,
            "status": ....
        }

### How to Run Mock Employee API (Server module)

Start **Server** Spring Boot application.
`./gradlew server:bootRun`

Each invocation of **Server** application triggers a new list of mock employee data. While live testing, you'll want to keep
this server running if you require consistent data. Additionally, the web server will randomly choose when to rate
limit requests, so keep this mind when designing/implementing the actual Employee API.

_Note_: Console logs each mock employee upon startup.

### Code Formatting

This project utilizes Gradle plugin [Diffplug Spotless](https://github.com/diffplug/spotless/tree/main/plugin-gradle) to enforce format
and style guidelines with every build.

To resolve any errors, you must run **spotlessApply** task.
`./gradlew spotlessApply`
```

</details>
