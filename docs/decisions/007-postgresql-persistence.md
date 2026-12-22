# ADR-007: PostgreSQL Persistence

## Status

Accepted — 2026-12-22

## Context

QueueLab must support saving, retrieving, and
deleting simulation configurations and results.

## Decision

Use PostgreSQL with Spring Data JPA and Flyway.

Store configurations and results in related tables.

Persist both records within a single transaction.

## Rationale

- Relational data integrity.
- Transactional consistency.
- Mature Java ecosystem integration.
- Version-controlled database migrations.
- Open-source database technology.

## Consequences

Persistence introduces additional infrastructure
and integration testing requirements.

The simulation core remains independent of PostgreSQL.

Database integration is deferred until v0.4.0.
