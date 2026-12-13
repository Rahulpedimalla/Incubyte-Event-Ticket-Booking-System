# Incubyte Event Ticket Booking System

Full-stack ticket booking application: Java 17, Spring Boot, PostgreSQL, React and Tailwind CSS.

**Assessment compatibility warning:** The supplied Incubyte assessment lists Node.js/TypeScript, Python or Ruby for the backend. This implementation uses Java/Spring Boot at the candidate's request. Confirm with Incubyte whether Java is acceptable before submission.

## Requirements
- JDK 17, Maven 3.9+, PostgreSQL 14+
- Node.js 20+ and npm
- Eclipse IDE with Maven support

## Database
Create a database named `event_ticket_booking`:
```sql
CREATE DATABASE event_ticket_booking;
```
Set environment variables before starting the backend:
- `DB_URL` defaults to `jdbc:postgresql://localhost:5432/event_ticket_booking`
- `DB_USERNAME` defaults to `postgres`
- `DB_PASSWORD` must be set to your local PostgreSQL password
- `JWT_SECRET` should be a random secret of at least 32 characters
- `CORS_ALLOWED_ORIGINS` defaults to `http://localhost:5173`

Or copy `backend/src/main/resources/application-local.example.properties` to `application-local.properties` and add your credentials. Do not commit that file.

## Backend
Import the `backend` folder into Eclipse: File → Import → Maven → Existing Maven Projects.
Run:
```bash
cd backend
mvn clean test
mvn spring-boot:run
```
API base URL: `http://localhost:8080/api`

## Frontend
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`. The frontend calls `http://localhost:8080/api` by default. Set `VITE_API_BASE_URL` to override.

## Create an admin
Register a normal account, then promote it in PostgreSQL:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```
Log out and log in again to receive a token with the ADMIN role. Public admin registration is intentionally disabled.

## API
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/events`
- `GET /api/events/search?q=&fromDate=&toDate=&minPrice=&maxPrice=`
- `POST /api/events` (ADMIN)
- `PUT /api/events/{id}` (ADMIN)
- `DELETE /api/events/{id}` (ADMIN)
- `POST /api/events/{id}/add-seats` (ADMIN)
- `POST /api/events/{id}/book`
- `GET /api/bookings/me`
- `POST /api/bookings/{id}/cancel`

## TDD and submission
Run `mvn test`; only report the results actually produced on your machine. The project includes initial unit and context tests, but you should expand coverage for every business rule and run the complete suite. Create a fresh Git repository and make meaningful commits. The assessment requires the complete, unedited AI chat history in `prompts/`; add your actual exported ChatGPT conversation(s), not a summary. Include screenshots and a test report before submitting.

`spring.jpa.hibernate.ddl-auto=update` is for local development, not production migrations. Use strong secrets and never commit credentials.
