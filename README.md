# Finance App

A personal finance management REST API built as a learning project, developed with the assistance of AI (Claude by Anthropic).

This project was designed to practice real-world backend development with modern Java and Spring Boot, covering authentication, business rules, testing, and API documentation.

## About

This is a training project and should not be used in production environments without proper security review and hardening.

The development process involved using AI as a pair programming tool — writing prompts, reviewing generated code, questioning decisions, and learning from the iteration. Knowing how to work effectively with AI is a skill in itself.

## Features

- Multi-user system with JWT authentication
- Account management (Checking, Savings, Credit Card, Investment)
- Transaction tracking with automatic balance updates
- Custom categories per user
- Recurring transactions with automatic generation via scheduled job
- Fund transfers between accounts (atomic double-entry)
- Centralized error handling with meaningful HTTP status codes
- API documentation with Swagger UI

## Tech Stack

- **Java 25**
- **Spring Boot 4.0.6**
- **Spring Security** — stateless JWT authentication
- **Spring Data JPA + Hibernate**
- **PostgreSQL** — primary database
- **Flyway** — database migrations
- **Lombok + MapStruct** — boilerplate reduction and object mapping
- **Docker + Docker Compose** — local environment
- **JUnit 5 + Mockito** — unit tests
- **Testcontainers** — integration tests with real PostgreSQL
- **Swagger UI (springdoc-openapi 3.0.3)** — API documentation

## Architecture

The project is organized by feature (vertical slicing), not by layer:

    src/main/java/com/financeapp/
    ├── user/          # Registration, authentication, JWT
    ├── account/       # Account management
    ├── category/      # Transaction categories
    ├── transaction/   # Income and expense entries
    ├── transfer/      # Atomic transfers between accounts
    ├── recurring/     # Recurring transaction rules and job
    └── common/        # Shared config, error handling, base classes

Key decisions:
- **UUID primary keys** — avoids exposing sequential IDs in the API
- **BigDecimal for monetary values** — prevents floating point precision issues
- **Instant for timestamps** — timezone-aware audit fields
- **Flyway manages schema** — JPA only validates, never auto-creates tables
- **Transactional atomicity** — balance updates and transfers are always atomic

## Prerequisites

- Java 25+
- Docker and Docker Compose

## Running Locally

**1. Clone the repository**

    git clone https://github.com/edersondonde/financeapp.git
    cd financeapp

**2. Set environment variables**

    export JWT_SECRET=your-secret-key-with-at-least-32-characters

**3. Start the database**

    docker compose up -d

**4. Run the application**

    ./gradlew bootRun

The API will be available at `http://localhost:8080`.

## API Documentation

With the application running, access the interactive Swagger UI at:

    http://localhost:8080/swagger-ui/index.html

Authentication endpoints are public. All other endpoints require a Bearer token obtained via `/api/v1/auth/login` or `/api/v1/auth/register`.

## Running Tests

    ./gradlew test

Integration tests use Testcontainers and require Docker to be running.

## Main Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Authenticate and get JWT token |
| GET/POST | `/api/v1/accounts` | List and create accounts |
| GET/POST | `/api/v1/categories` | List and create categories |
| GET/POST | `/api/v1/transactions` | List and create transactions |
| POST | `/api/v1/transfers` | Create a transfer between accounts |
| GET/POST | `/api/v1/recurring-transactions` | Manage recurring rules |

## License

MIT