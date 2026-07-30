# SunCode Backend

REST API for finding duplicate and unique rows in a PostgreSQL database, built with Java 25 and Spring Boot 4.1.

## Architecture

The project follows a layered architecture:

```
        ┌──────────────┐
        │  Controller  │  ← HTTP requests
        │  REST · CORS │  → JSON response
        └──────┬───────┘
               │  calls
        ┌──────▼───────┐
        │   Service    │  ← business logic
        │   SQL logic  │  → column validation
        └──────┬───────┘
               │  queries
        ┌──────▼───────┐
        │  Repository  │  ← JPA/ORM
        │  data access │  → entities
        └──────┬───────┘
               │  maps
        ┌──────▼───────┐
        │   Entity     │  ← DB table mapping
        │   JPA model  │  → tabela_testowa
        └──────────────┘
```

Each layer has a single responsibility and depends only on the layer below it.

## Tech Stack

- Java 25, Spring Boot 4.1.0
- Spring Data JPA / Hibernate
- PostgreSQL (production), H2 (tests, PostgreSQL mode)
- Lombok, Maven

## Getting Started

1. Create a PostgreSQL database named `suncode` and import `baza_danych_testowa.sql`
2. Configure credentials in `src/main/resources/application.properties`
3. Run:

```bash
mvn spring-boot:run
```

Server starts at `http://localhost:8080`.

## API Endpoints

| Endpoint | Description |
|---|---|
| `GET /api/data/columns` | List available filterable columns |
| `GET /api/data?column={name}&mode=duplicates` | Rows with duplicate values |
| `GET /api/data?column={name}&mode=unique` | Rows with unique values |

## Tests

```bash
mvn test
```

Integration tests use H2 in PostgreSQL compatibility mode.
