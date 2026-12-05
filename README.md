# SlotWise – Appointment Booking REST API

A backend appointment booking system built with Java and Spring Boot. SlotWise provides REST APIs for booking, retrieving, cancelling and rescheduling appointments, with safeguards against overlapping bookings and concurrent booking conflicts.

## Features

- **Appointment Management:** Create, retrieve, cancel and reschedule appointments.
- **Provider Management:** Associate appointments with providers.
- **Conflict Detection:** Prevent overlapping appointments for the same provider.
- **Concurrency Handling:** Use pessimistic database locking to protect against simultaneous booking conflicts.
- **Request Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Centralized Exception Handling:** Return consistent error responses through a global exception handler.
- **API Documentation:** Interactive API documentation using Swagger UI and OpenAPI.
- **Automated Testing:** Unit, integration and concurrent booking tests.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring WebMVC | REST API development |
| Spring Data JPA | Database access and ORM |
| MySQL 8.4 | Relational database |
| Jakarta Bean Validation | Request validation |
| Maven | Build and dependency management |
| JUnit 5 | Testing |
| Mockito | Mock-based unit testing |
| MockMvc | API integration testing |
| JaCoCo | Code coverage |
| Swagger / OpenAPI | API documentation |
| Docker Compose | Local MySQL environment |

## Architecture

SlotWise follows a layered architecture to separate API handling, business logic and database operations.

```text
                 Client
                   |
                   v
          AppointmentController
                   |
                   v
           AppointmentService
                   |
                   v
       AppointmentServiceImpl
                   |
                   v
          AppointmentRepository
                   |
                   v
                 MySQL
```

### Layer Responsibilities

- **Controller:** Handles HTTP requests and responses.
- **Service:** Implements appointment booking rules and business logic.
- **Repository:** Handles database operations using Spring Data JPA.
- **Entity:** Represents database entities and relationships.
- **DTO:** Separates API request and response structures.
- **Exception Handler:** Centralizes application-level exception responses.

## Appointment Business Rules

SlotWise implements several rules to maintain appointment consistency:

1. A customer must provide valid appointment details.
2. The selected provider must exist.
3. Appointment start time must be in the future.
4. Appointment end time must be after its start time.
5. A provider cannot have overlapping BOOKED appointments.
6. Back-to-back appointments are allowed.
7. Only BOOKED appointments can be cancelled or rescheduled.
8. Rescheduling checks for conflicts while excluding the appointment being rescheduled.

### Concurrency Handling

One of the important challenges in appointment booking systems is handling simultaneous booking requests for the same time slot.

For example, two customers may attempt to book the same provider and time slot simultaneously.

SlotWise addresses this using:

- Database transactions.
- Pessimistic write locking on the provider record.
- Appointment availability checks within the transactional workflow.
- Database refresh operations to work with the latest persisted appointment state.

This approach helps prevent duplicate bookings caused by concurrent requests.

## REST API Endpoints

Base URL:

```text
http://localhost:8081/api/appointments
```

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/appointments` | Create an appointment |
| GET | `/api/appointments` | Retrieve all appointments |
| GET | `/api/appointments/{id}` | Retrieve an appointment by ID |
| PATCH | `/api/appointments/{id}/cancel` | Cancel an appointment |
| PATCH | `/api/appointments/{id}/reschedule` | Reschedule an appointment |

### Create Appointment

`POST /api/appointments`

Request body:

```json
{
  "customerName": "Rahul Sharma",
  "providerId": 1,
  "serviceName": "General Consultation",
  "startTime": "2027-01-15T10:00:00",
  "endTime": "2027-01-15T11:00:00"
}
```

Successful response: `201 Created`

### Get All Appointments

`GET /api/appointments`

Returns the list of appointments.

Successful response: `200 OK`

### Get Appointment By ID

`GET /api/appointments/{id}`

Returns an appointment using its unique ID.

### Cancel Appointment

`PATCH /api/appointments/{id}/cancel`

Cancels an appointment if its current status is `BOOKED`.

### Reschedule Appointment

`PATCH /api/appointments/{id}/reschedule`

Request body:

```json
{
  "startTime": "2027-01-16T10:00:00",
  "endTime": "2027-01-16T11:00:00"
}
```

Updates the appointment schedule after validating the requested time slot.

### Appointment Status

Appointments support the following statuses:

- `BOOKED`
- `CANCELLED`
- `COMPLETED`

## Error Handling

The application uses a centralized `GlobalExceptionHandler` to provide consistent error responses.

Example:

```json
{
  "message": "Appointment not found with ID: 10"
}
```

Common HTTP status codes:

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 201 | Appointment created |
| 400 | Invalid request or business rule violation |
| 404 | Requested resource not found |

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 21
- Maven
- Docker Desktop
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/ShreyoPaul/Slotwise-api.git
cd Slotwise-api
```

### 2. Configure Environment Variables

The application uses environment variables for database credentials.

Example PowerShell configuration:

```powershell
$env:MYSQL_DATABASE="slotwise"
$env:MYSQL_USER="slotwise_user"
$env:MYSQL_PASSWORD="your_password"
$env:MYSQL_ROOT_PASSWORD="your_root_password"

$env:DB_USERNAME=$env:MYSQL_USER
$env:DB_PASSWORD=$env:MYSQL_PASSWORD
```

Use your own local credentials. Do not commit passwords or secrets to GitHub.

### 3. Start MySQL

Start the MySQL container using Docker Compose:

```bash
docker compose up -d
```

The application uses MySQL 8.4.

For integration tests, make sure the test database `slotwise_test` exists in your MySQL instance.

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application starts at:

```text
http://localhost:8081
```

### 5. Access Swagger UI

Explore and test the REST APIs through the interactive documentation:

```text
http://localhost:8081/swagger-ui.html
```

OpenAPI specification:

```text
http://localhost:8081/v3/api-docs
```

## Testing

SlotWise uses JUnit 5, Mockito and MockMvc for automated testing.

The test suite covers:

- Appointment creation and retrieval.
- Appointment cancellation and rescheduling.
- Input validation.
- Appointment overlap detection.
- Business rule enforcement.
- Exception handling.
- Concurrent booking scenarios.

Run the complete test suite:

```bash
mvn clean verify
```

## Test Coverage

Latest JaCoCo report:

| Metric | Coverage |
|---|---:|
| Instruction Coverage | 93% |
| Branch Coverage | 88% |
| Class Coverage | 100% |

**Automated Tests:** 44 passing tests.

Generate the JaCoCo report:

```bash
mvn jacoco:report
```

Report location:

```text
target/site/jacoco/index.html
```

### Concurrent Booking Test

A concurrency integration test submits 500 simultaneous booking requests for the same provider and time slot.

Expected result:

- 1 successful booking.
- 499 rejected requests.
- No duplicate appointment for the requested slot.

This test validates the application's concurrency protection under the tested scenario.

## Future Improvements

Potential areas for further development:

- Database indexing and query optimization.
- Logging and application monitoring.
- Containerization and deployment.
- Authentication and authorization.
- Improved scalability for high-volume booking workloads.

## Author

**Shreyo Paul**

Java Backend Development | Spring Boot | REST APIs | MySQL

[GitHub](https://github.com/ShreyoPaul)

---

*SlotWise is a backend engineering project focused on REST API design, relational database management, transaction handling and concurrent appointment booking.*
