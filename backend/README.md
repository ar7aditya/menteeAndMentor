# Mentorship Onboarding Portal - Backend

Java 17 Spring Boot backend for the Mentorship Onboarding UI Portal.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.x**
- **Spring Security + JWT** for authentication
- **Spring Data JPA** for persistence
- **MySQL 8.x** for production database
- **H2** for local development database
- **Flyway** for database migrations
- **Lombok** for boilerplate reduction
- **MapStruct** for DTO mapping

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x (for production profile)

### Run with H2 (Default - Local Development)

```bash
cd backend
mvn spring-boot:run
```

The application will start at `http://localhost:8080/api`

- H2 Console: `http://localhost:8080/api/h2-console`
  - JDBC URL: `jdbc:h2:mem:menteeportal`
  - Username: `sa`
  - Password: (empty)

### Run with MySQL

1. Create MySQL database:
```sql
CREATE DATABASE menteeportal;
```

2. Run with MySQL profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql \
  -DDB_HOST=localhost \
  -DDB_PORT=3306 \
  -DDB_NAME=menteeportal \
  -DDB_USERNAME=root \
  -DDB_PASSWORD=yourpassword
```

Or set environment variables and run:
```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=menteeportal
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## Default Users (Seeded Data)

All users have password: `admin123`

| Email | Role | Name |
|-------|------|------|
| superadmin@company.com | Super Admin | Super Admin |
| admin@company.com | Admin | Alex Johnson |
| sarah@company.com | Mentor | Sarah Smith |
| mike@company.com | Mentor | Mike Chen |
| emma@company.com | Mentee | Emma Wilson |
| james@company.com | Mentee | James Brown |
| lisa@company.com | Mentee | Lisa Davis |
| robert@company.com | Mentee | Robert Taylor |

## API Endpoints

Base URL: `http://localhost:8080/api`

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | Login with email/password |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/forgot-password` | Request password reset |
| POST | `/auth/reset-password` | Reset password with token |
| POST | `/auth/change-password` | Change password (authenticated) |
| GET | `/auth/me` | Get current user |
| POST | `/auth/logout` | Logout |

### Users

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/users` | List all users | Admin |
| GET | `/users/{id}` | Get user by ID | Admin, Owner |
| POST | `/users` | Create user | Admin |
| PUT | `/users/{id}` | Update user | Admin, Owner |
| PATCH | `/users/{id}/deactivate` | Deactivate user | Admin |
| PATCH | `/users/{id}/activate` | Activate user | Admin |
| GET | `/users/mentors` | List all mentors | Admin |
| GET | `/users/mentors/{id}` | Get mentor by ID | All |
| GET | `/users/mentees` | List all mentees | Admin, Mentor |
| GET | `/users/mentees/{id}` | Get mentee by ID | Admin, Mentor, Owner |

### Programs

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/programs` | List all programs | All |
| GET | `/programs/{id}` | Get program by ID | All |
| GET | `/programs/active` | List active programs | All |
| GET | `/programs/year/{year}` | List programs by year | All |
| POST | `/programs` | Create program | Admin |
| PUT | `/programs/{id}` | Update program | Admin |
| DELETE | `/programs/{id}` | Delete program | Super Admin |
| PATCH | `/programs/{id}/activate` | Activate program | Admin |
| PATCH | `/programs/{id}/deactivate` | Deactivate program | Admin |

### Mentor-Mentee Mappings

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/programs/{programId}/mappings` | List mappings by program | Admin |
| POST | `/programs/{programId}/mappings` | Create mapping | Admin |
| GET | `/mappings/{id}` | Get mapping by ID | Admin |
| PUT | `/mappings/{id}` | Update mapping | Admin |
| DELETE | `/mappings/{id}` | Delete mapping | Super Admin |
| GET | `/mentors/{mentorId}/mentees` | Get mentees by mentor | Admin, Mentor |
| GET | `/mentees/{menteeId}/mentor` | Get mentor by mentee | All |

## Project Structure

```
backend/
├── pom.xml
├── src/main/java/com/company/menteeportal/
│   ├── MenteePortalApplication.java
│   ├── config/           # Security, JWT, CORS configuration
│   ├── common/           # Shared entities, DTOs, exceptions, enums
│   ├── auth/             # Authentication module
│   ├── user/             # User management module
│   ├── program/          # Mentorship programs module
│   └── mapping/          # Mentor-mentee mapping module
├── src/main/resources/
│   ├── application.yml   # Application configuration
│   └── db/migration/     # Flyway migrations
│       ├── h2/           # H2-specific migrations
│       └── *.sql         # MySQL migrations
└── src/test/
```

## Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `JWT_SECRET` | (dev key) | Base64 encoded JWT signing key (min 256 bits) |
| `DB_HOST` | localhost | MySQL host |
| `DB_PORT` | 3306 | MySQL port |
| `DB_NAME` | menteeportal | MySQL database name |
| `DB_USERNAME` | root | MySQL username |
| `DB_PASSWORD` | password | MySQL password |

### CORS

Allowed origins: `http://localhost:5173`, `http://localhost:3000`

## Development

### Build

```bash
mvn clean package
```

### Run Tests

```bash
mvn test
```

### Generate JAR

```bash
mvn package -DskipTests
java -jar target/mentee-portal-1.0.0-SNAPSHOT.jar
```

## Phase 1 Complete

This phase includes:
- [x] Project setup (Java 17, Spring Boot 3.2)
- [x] Security configuration (JWT, RBAC)
- [x] User module (User, Mentor, Mentee entities)
- [x] Auth module (Login, Refresh, Password management)
- [x] Program module (Mentorship programs)
- [x] Mapping module (Mentor-mentee relationships)
- [x] Database migrations (Flyway)
- [x] Seed data for development

## Next Phases

- Phase 2: Tasks, Milestones, Learning Journey
- Phase 3: Notifications, Gamification
- Phase 4: Talent/Portfolio, Analytics
- Phase 5: Kafka integration, Performance optimization
