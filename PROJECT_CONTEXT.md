# Banking Transaction & Account Management API

## 1. Overview

A learning-oriented REST API that simulates basic banking operations. Its main objective is to develop practical Java backend skills. It is also a portfolio project for junior backend developer positions.

Understanding the implementation is more important than adding advanced features.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2 | Backend framework |
| Maven | Build management |
| Spring MVC | REST API |
| PostgreSQL | Database |
| Flyway | Database schema versions |
| Docker Compose | Local PostgreSQL, optionally the application too |
| Spring Data JPA / Hibernate | Data access and ORM |
| JUnit 5, Mockito | Unit testing |
| Testcontainers | Integration tests against real PostgreSQL |
| Spring Security, JWT | Authentication and authorization |
| OpenAPI / Swagger | API documentation |

## 3. MVP Scope

1. Customer management
2. Bank account management
3. Deposit
4. Withdrawal
5. Money transfer
6. Transaction history
7. Basic authentication and authorization

**Out of scope:** microservices, Kafka, Redis, Kubernetes, Outbox Pattern, complex double-entry accounting, unnecessary enterprise architecture or design patterns.

## 4. Architecture

A single application (monolith) with a simple layered architecture:

- **Controller:** HTTP requests and responses
- **Service:** business rules and transaction boundaries
- **Repository:** data access

Supporting types: entities, DTOs and exceptions.

## 5. Business Rules

- Monetary values use `BigDecimal`.
- An account cannot have a negative balance.
- A withdrawal or transfer cannot exceed the available balance.
- A transfer needs valid source and destination accounts.
- A transfer is atomic: both balance updates succeed or neither does.
- Every operation that changes a balance runs in a database transaction.
- Every operation that changes a balance is protected against concurrent updates.
- Transaction history is maintained.
- Input is validated.
- A customer sees and uses only their own accounts. A transfer may go to any active account.
- An account is closed, not deleted, and only when its balance is zero. A closed account accepts no operations.
- Transaction records are never changed or deleted.

## 6. Design Choices

The reasons are written in `DECISIONS.md` as each module is reviewed. A choice may change during the review.

| Topic | Choice |
|---|---|
| Schema management | Flyway creates the tables, Hibernate only validates them |
| Customer and user | One entity: the customer logs in |
| Account access | Owner only, no admin role |
| Account removal | Closed with a status |
| Currency | Single |
| Transfer record | One row per affected account, linked by `transfer_id` |
| Concurrency control | Pessimistic row locks |

## 7. Roadmap

The MVP is built. Next is the module-by-module review in `PROGRESS.md`.

## 8. Definition of Done

A feature is complete only when:

- Its expected behavior is verified and relevant tests pass.
- I can explain how it works and why it was built this way.
- Important decisions are recorded in `DECISIONS.md`.
- It does not add unnecessary complexity.

## 9. Development Environment

macOS (Apple Silicon), IntelliJ IDEA, Git and GitHub, Docker Desktop, Postman.

## 10. Status

See `PROGRESS.md`.
