# Decisions

Why the project is built the way it is. Entries are written by me, in my own words. If I cannot fill in "Why", I have not understood the decision yet.

## To Write

Already chosen, reasons not written yet. Write each one while reviewing its module:

- [ ] Java 21
- [ ] Spring Boot 4.2
- [ ] PostgreSQL
- [ ] Layered architecture
- [ ] Flyway instead of Hibernate creating the tables
- [ ] Customer and user as one entity
- [ ] JWT instead of server-side sessions
- [ ] 404 instead of 403 for somebody else's account
- [ ] Closing accounts instead of deleting them
- [ ] One transaction row per affected account
- [ ] Pessimistic instead of optimistic locking
- [ ] Tests against real PostgreSQL instead of H2

## Template

Copy this block for each decision. Add new entries at the end and do not delete old ones. If a decision changes, write a new entry and mark the old one as replaced.

### D-000: Title

- **Date:**
- **Status:** Accepted / Replaced by D-000
- **Problem:** What did I have to decide?
- **Options:** What were the realistic alternatives?
- **Decision:** What did I choose?
- **Why:** Why this one, for this project?
- **Downside:** What do I give up, and when would I choose differently?

## Entries

