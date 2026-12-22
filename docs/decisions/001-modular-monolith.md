# ADR-001: Modular Monolithic Architecture

## Status

Accepted — 2026-12-22

## Context

QueueLab requires a simulation engine, an application
layer, a REST API, and database persistence.

The project has a limited initial scope and does not
require independently deployed backend services.

## Decision

Use a modular monolithic backend with a separate
Angular frontend.

## Rationale

- Simpler development and deployment.
- Clear separation of responsibilities.
- Reduced infrastructure complexity.
- Easier debugging and integration testing.

## Consequences

The backend is deployed as a single application.
Internal module boundaries must remain explicit.

Microservices are not required for the initial release.
