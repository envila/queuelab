# ADR-006: Independent Simulation State

## Status

Accepted — 2026-12-22

## Context

The application may execute multiple simulations
sequentially or through concurrent HTTP requests.

Shared mutable state could contaminate results.

## Decision

Initialize independent mutable state for each simulation.

Do not share mutable simulation engine instances
between concurrent requests.

## Rationale

- Prevent state leakage between executions.
- Preserve reproducibility.
- Simplify concurrency management.
- Improve test isolation.

## Consequences

Each execution requires its own simulation state.

The initial engine processes events sequentially.

Concurrent execution must use independent engine
instances or equivalent isolated execution contexts.
