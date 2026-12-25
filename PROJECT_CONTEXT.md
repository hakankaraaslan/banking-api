# Banking Transaction & Account Management API

## 1. Overview

A learning-oriented REST API that simulates basic banking operations. Its main objective is to develop practical Java backend skills. It is also a portfolio project for junior backend developer positions.

Understanding the implementation is more important than adding advanced features.

## 2. Technology Stack

| Technology | Purpose | Introduced in |
|---|---|---|
| Java 21 | Programming language | Phase 0 |
| Spring Boot (version: see Open Decisions) | Backend framework | Phase 0 |
| Maven | Build management | Phase 0 |
| Spring MVC | REST API | Phase 1 |
| PostgreSQL | Database | Phase 2 |
| Docker Compose | Local PostgreSQL | Phase 2 |
| Spring Data JPA / Hibernate | Data access and ORM | Phase 2 |
| JUnit 5, Mockito | Unit testing | Phase 3 |
| Testcontainers | Integration tests against real PostgreSQL | Phase 4 |
| Spring Security, JWT | Authentication and authorization | Phase 5 |
| OpenAPI / Swagger | API documentation | Phase 6 |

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

More rules are added when the relevant feature is developed.

## 6. Open Decisions

None of these is decided. Remove a row once the decision is recorded in `DECISIONS.md`, and update the affected section here.

| Decision | Needed before | Options | Suggestion |
|---|---|---|---|
| Spring Boot version | Phase 0 | 4.2.x, 4.1.x | 4.2.x |
| Schema management | Phase 2 | Hibernate auto-DDL, Flyway | Flyway |
| Customer and User relation | Phase 3 | One entity, two linked entities | To be discussed |
| Account access rules | Phase 3 | Owner only, owner plus admin role | To be discussed |
| Account removal | Phase 3 | Delete, close with a status | Close with a status |
| Currency | Phase 3 | Single, one per account | Single |
| Transfer record model | Phase 4 | One record per transfer, one per affected account | To be discussed |
| Transaction record changes | Phase 4 | Editable, never changed or deleted | Never changed or deleted |
| Concurrency control | Phase 4 | Optimistic locking, pessimistic locking | To be discussed |

## 7. Roadmap

The order may change as we learn.

| Phase | Content |
|---|---|
| 0. Project Setup | Java 21, Spring Boot, Maven, IntelliJ, Git, GitHub |
| 1. Spring Boot Fundamentals | Application structure, dependency injection, REST controller, HTTP |
| 2. Database Integration | PostgreSQL with Docker Compose, entity, repository, JPA/Hibernate, schema management |
| 3. Customer & Account Management | CRUD, DTO, validation, exception handling, service layer, first unit tests |
| 4. Banking Operations | Deposit, withdrawal, transfer, `BigDecimal`, transactions, concurrency, integration tests |
| 5. Security | Spring Security, authentication, JWT, authorization, security tests |
| 6. Test Review & API Documentation | Close test gaps, OpenAPI / Swagger |
| 7. Finalization | Run the application with Docker Compose, README, GitHub cleanup, project review |

## 8. Definition of Done

A feature is complete only when:

- Its expected behavior is verified and relevant tests pass.
- The user can explain how it works and why it was built this way.
- Important decisions are recorded in `DECISIONS.md`.
- It does not add unnecessary complexity.

## 9. Development Environment

macOS (Apple Silicon), IntelliJ IDEA, Git and GitHub, Docker Desktop, Postman.

## 10. Status

The project was restarted from scratch. Do not assume any implementation exists until it is verified in the repository. See `PROGRESS.md`.
