# ADR-003: Independent Simulation Core

## Status

Accepted — 2026-12-22

## Context

Simulation behavior must be testable independently
of web frameworks and database infrastructure.

## Decision

Implement the simulation core using pure Java 21,
without Spring Boot or persistence dependencies.

## Rationale

- Fast and isolated unit testing.
- Reduced coupling.
- Improved portability.
- Clear separation between domain and infrastructure.

## Consequences

Application services must coordinate the simulation
core and external infrastructure.

API DTOs and persistence entities remain separate
from simulation domain objects.
