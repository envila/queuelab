# ADR-005: Deterministic Event Ordering

## Status

Accepted — 2026-12-22

## Context

Multiple simulation events may occur at the same
virtual timestamp.

Inconsistent ordering could produce different results
for identical simulation configurations.

## Decision

Order scheduled events by:

1. Timestamp.
2. Service completion before customer arrival.
3. Event sequence number.

Process all simultaneous service completions before
assigning waiting customers to available employees.

Select available employees by ascending identifier.

## Rationale

- Reproducible simulation results.
- Consistent FIFO behavior.
- Explicit handling of simultaneous events.
- Predictable automated testing.

## Consequences

Event processing must preserve the defined ordering.

Boundary conditions and simultaneous events require
dedicated automated tests.
