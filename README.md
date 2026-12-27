# Hospital Appointment System

A beginner-friendly REST API built with Java and Spring Boot. It allows patients to register, lets registered patients book appointments, prevents duplicate bookings, and looks up appointments by ID.

## Technology Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- H2 in-memory database
- Maven
- JUnit 5
- Jakarta Validation

## Features

- Register a patient with an automatically generated ID.
- View all registered patients.
- Book an appointment for an existing patient.
- Reject appointments in the past, including earlier times today.
- Prevent the same patient from booking the same date and time twice.
- Look up an appointment by its ID.
- Return consistent JSON errors with suitable HTTP status codes.
- Store data in an H2 in-memory database while the application is running.

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/hospital/
│   │   ├── HospitalApplication.java
│   │   ├── controller/
│   │   │   ├── PatientController.java
│   │   │   └── AppointmentController.java
│   │   ├── dto/
│   │   │   ├── PatientRequest.java
│   │   │   ├── PatientResponse.java
│   │   │   ├── AppointmentRequest.java
│   │   │   ├── AppointmentResponse.java
│   │   │   └── ApiError.java
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── ResourceNotFoundException.java
│   │   │   ├── DuplicateAppointmentException.java
│   │   │   └── InvalidAppointmentException.java
│   │   ├── model/
│   │   │   ├── Patient.java
│   │   │   └── Appointment.java
│   │   ├── repository/
│   │   │   ├── PatientRepository.java
│   │   │   └── AppointmentRepository.java
│   │   └── service/
│   │       ├── PatientService.java
│   │       └── AppointmentService.java
│   └── resources/application.properties
└── test/
    └── java/com/example/hospital/HospitalApiIntegrationTest.java
```

## Prerequisites

- JDK 17 or newer
- Apache Maven 3.6.3 or newer
- Postman or another REST API client (optional)

No external database installation is required.

## Run the Application

Open a terminal in the project root and run:

```bash
mvn spring-boot:run
```

The API is available at `http://localhost:8080`.

## API Endpoints

| HTTP Method | Endpoint | Description | Success status |
|---|---|---|---|
| POST | `/api/patients` | Register a patient | 201 Created |
| GET | `/api/patients` | Get all patients | 200 OK |
| POST | `/api/appointments` | Book an appointment | 201 Created |
| GET | `/api/appointments/{id}` | Get an appointment by ID | 200 OK |

### 1. Register a Patient

**POST** `http://localhost:8080/api/patients`

Request body:

```json
{
  "name": "Aarav Sharma",
  "age": 21,
  "contactNumber": "9876543210"
}
```

Example response:

```json
{
  "id": 1,
  "name": "Aarav Sharma",
  "age": 21,
  "contactNumber": "9876543210"
}
```

### 2. Get All Patients

**GET** `http://localhost:8080/api/patients`

Returns a JSON array of registered patients.

### 3. Book an Appointment

First register a patient and use its returned ID as `patientId`.

**POST** `http://localhost:8080/api/appointments`

Request body:

```json
{
  "patientId": 1,
  "appointmentDate": "2027-01-15",
  "appointmentTime": "10:30:00",
  "reason": "Regular check-up"
}
```

The date must be today or a future date. For today's date, the time must also be in the future. Dates use `YYYY-MM-DD`; times use `HH:mm:ss`.

Example response:

```json
{
  "id": 1,
  "patientId": 1,
  "patientName": "Aarav Sharma",
  "appointmentDate": "2027-01-15",
  "appointmentTime": "10:30:00",
  "reason": "Regular check-up"
}
```

### 4. Get an Appointment by ID

**GET** `http://localhost:8080/api/appointments/1`

Returns the appointment when it exists. An unknown ID returns 404 Not Found.

## Error Responses

All application errors use the same JSON structure:

```json
{
  "timestamp": "2026-12-27T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "This patient already has an appointment at the selected date and time."
}
```

Common HTTP status codes:

- `400 Bad Request`: missing or invalid fields, invalid date/time, or an appointment in the past.
- `404 Not Found`: patient or appointment ID does not exist.
- `409 Conflict`: the patient already has an appointment at that date and time.
- `200 OK`: successful GET request.
- `201 Created`: patient or appointment created successfully.

## H2 Console

Start the application and open:

`http://localhost:8080/h2-console`

Use these settings:

- JDBC URL: `jdbc:h2:mem:hospitaldb`
- User Name: `sa`
- Password: leave blank

The H2 database is in memory. Its data is cleared when the application stops.

## Run the Tests

Run all automated tests from the project root:

```bash
mvn test
```

The integration tests cover patient registration, getting all patients, successful appointment booking, finding an appointment, duplicate booking rejection, booking for a missing patient, searching for a missing appointment, invalid patient details, past appointments, and invalid date/time formats.
