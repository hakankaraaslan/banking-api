# Project Progress

Last updated: 2026-12-25

## Current Phase

Module-by-module review of the finished MVP

## Completed

- MVP implemented with tests: customers, login, accounts, deposits, withdrawals, transfers, transaction history
- API documentation, Postman collection, Docker setup

## Review

A module is done when I can explain it without looking at the code, and its entries in `DECISIONS.md` are written.

- [ ] 1. Customer: layers, dependency injection, DTO, validation, error handling
- [ ] 2. Login: filter chain, BCrypt, JWT
- [ ] 3. Account: entity mapping, lazy loading, Flyway, ownership
- [ ] 4. Deposit and withdrawal: `BigDecimal`, `@Transactional`, row locks
- [ ] 5. Transfer and history: atomicity, deadlocks, paging
- [ ] 6. Tests: unit tests with mocks, integration tests with PostgreSQL

## After the Review

- [ ] Add one small feature from start to finish by myself

## Known Issues

See Known Limitations in `README.md`.
