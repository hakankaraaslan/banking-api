# Banking Transaction & Account Management API

This is a reference project I use to study Java backend development. It was built with AI assistance, and I review and document the design decisions myself.

A small REST API that simulates basic banking: customers, accounts, deposits, withdrawals, transfers and transaction history. It is kept small on purpose, so that every part can be read and explained.

**Stack:** Java 21, Spring Boot 4.2, Spring Security (JWT), Spring Data JPA / Hibernate, PostgreSQL, Flyway, JUnit 5, Mockito, Testcontainers, Docker Compose, OpenAPI

## What It Demonstrates

- **Correct balances under concurrency.** Balance changes lock the account row (`SELECT ... FOR UPDATE`), and transfers lock both rows in a fixed order to avoid deadlocks.
- **Atomic transfers.** Both balances and both history rows are saved together, or nothing is.
- **Ownership checks.** The customer id comes from the verified token, never from the request. Somebody else's account answers 404.
- **Rules inside the entity.** `Account` has no `setBalance()`, so no service can skip the balance check.
- **Tests against a real PostgreSQL**, including tests that run withdrawals and transfers at the same time.

## Run It

You need Docker. For the second option you also need Java 21.

```bash
cp .env.example .env    # then set DB_PASSWORD and JWT_SECRET (openssl rand -hex 32)
```

Everything in Docker:

```bash
docker compose --profile app up --build
```

Or only the database in Docker, and the application from the IDE or Maven:

```bash
docker compose up -d
./mvnw spring-boot:run
```

If the database does not start because port 5432 is already in use, for example by a local PostgreSQL, set `DB_PORT=5433` in `.env`.

- Swagger UI: http://localhost:8080/swagger-ui.html
- Postman: import `postman/banking-api.postman_collection.json` and run the requests from top to bottom

## Test It

```bash
./mvnw test
```

Docker must be running, because Testcontainers starts a temporary PostgreSQL.

## Endpoints

| Method | Path | Purpose | Token |
|---|---|---|---|
| POST | `/api/customers` | Register | No |
| POST | `/api/auth/login` | Log in and get a token | No |
| GET, PUT | `/api/customers/me` | View or update own profile | Yes |
| POST, GET | `/api/accounts` | Open an account, list own accounts | Yes |
| GET | `/api/accounts/{id}` | View an account and its balance | Yes |
| POST | `/api/accounts/{id}/close` | Close an empty account | Yes |
| POST | `/api/accounts/{id}/deposits` | Deposit | Yes |
| POST | `/api/accounts/{id}/withdrawals` | Withdraw | Yes |
| POST | `/api/transfers` | Transfer to an account number | Yes |
| GET | `/api/accounts/{id}/transactions` | Transaction history, paged | Yes |

Errors use the standard `ProblemDetail` format: 400 invalid input, 401 not logged in, 404 not found or not yours, 409 conflict with existing data, 422 a banking rule does not allow it.

## Suggested Reading Order

| Step | Start with | Main question |
|---|---|---|
| 1. Customer | `CustomerController`, `CustomerService` | Why are controller, service and repository separate, and why are there DTOs? |
| 2. Login | `AuthService`, `SecurityConfig`, `JwtConfig` | What happens to a request before it reaches the controller? |
| 3. Account | `Account`, `AccountRepository` | Why does the entity check its own rules? |
| 4. Deposit and withdrawal | `TransactionService` | What goes wrong without `@Transactional` or without the lock? |
| 5. Transfer | `TransactionService.transfer` | Why does the lock order matter? |
| 6. Tests | `ConcurrencyIntegrationTest`, `TransactionServiceTest` | What can a mock prove, and what needs a real database? |

The commit history follows steps 1 to 5.

## Known Limitations

- A repeated request is executed twice. A real payment API would use an idempotency key.
- A token stays valid until it expires (1 hour). There is no logout or refresh token.
- Login attempts are not limited.
- Customers deposit into their own accounts freely, because there is no teller or external bank.
- One currency only.

## More

[PROJECT_CONTEXT.md](PROJECT_CONTEXT.md): scope and business rules. [DECISIONS.md](DECISIONS.md): why it is built this way. [PROGRESS.md](PROGRESS.md): current state.
