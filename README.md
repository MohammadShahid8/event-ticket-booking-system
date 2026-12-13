# Event Ticket Booking System

A full-stack Event Ticket Booking System built using Java, Spring Boot, MySQL, React, and REST APIs.

## Features

### Authentication
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based access for Customer and Admin.

### Event Management
- Create, update, and delete events (Admin).
- View upcoming events.
- Search events by name.
- Add seats to existing events.
- Unique event code validation.

### Ticket Booking
- Book one or more tickets.
- Validate ticket availability.
- Calculate and store total booking price.
- View personal booking history.
- Cancel bookings before the event starts.
- Restore available seats after cancellation.
- Prevent duplicate cancellation and unauthorized cancellation.

## Technology Stack

**Backend**
- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT
- Maven
- MySQL

**Frontend**
- React
- JavaScript
- Vite
- Axios
- React Router
- CSS

## Project Structure

```text
event-ticket-booking-system/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── services/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── index.css
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── prompts/
├── screenshots/
└── README.md
```

## Prerequisites

Install the following:

- Java 21
- Maven
- MySQL 8 or later
- Node.js and npm
- Git

## Backend Setup

1. Create a MySQL database:

```sql
CREATE DATABASE event_ticket_booking;
```

2. Open the backend directory:

```bash
cd backend
```

3. Configure the following environment variables before starting the application:

- `DB_URL`: `jdbc:mysql://localhost:3306/event_ticket_booking`
- `DB_USERNAME`: Your MySQL username
- `DB_PASSWORD`: Your MySQL password
- `JWT_SECRET`: A Base64-encoded secret containing at least 32 bytes of key material.

4. Run the backend:

```bash
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

## Frontend Setup

Open a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

## API Endpoints

### Authentication

| Method | Endpoint |
|---|---|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |

### Events

| Method | Endpoint |
|---|---|
| GET | `/api/events/upcoming` |
| GET | `/api/events/search?name=` |
| POST | `/api/events` |
| PUT | `/api/events/{eventId}` |
| DELETE | `/api/events/{eventId}` |
| POST | `/api/events/{eventId}/seats` |

### Bookings

| Method | Endpoint |
|---|---|
| POST | `/api/bookings` |
| GET | `/api/bookings/my-bookings` |
| PUT | `/api/bookings/{bookingId}/cancel` |

Protected endpoints require a valid JWT Bearer token. Event administration endpoints require the Admin role.

## Testing

Run backend tests:

```bash
cd backend
mvn clean test
```

The backend test suite currently passes **58 tests with 0 failures and 0 errors**.

## TDD Approach

The project was developed using the Test-Driven Development approach:

1. Write tests for the required functionality.
2. Implement code to pass the tests.
3. Refactor while keeping tests passing.

## My AI Usage

AI tools were used selectively as development assistance during this assignment.

They helped with:
- Understanding requirements and planning implementation.
- Debugging and resolving technical issues.
- Reviewing code and test cases.
- Improving frontend design and styling.
- Preparing documentation.

The implementation was reviewed, integrated, and tested locally. The original AI conversation history is maintained in the `prompts/` directory, with sensitive information redacted.

## Screenshots

Application screenshots will be added in the `screenshots/` directory.

## Author

Mohammad Shahid
