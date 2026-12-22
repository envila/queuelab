# ADR-004: Simulation Data Structures

## Status

Accepted — 2026-12-22

## Context

The simulation engine requires ordered event processing,
FIFO customer management, customer lookup, and employee
selection.

## Decision

Use the following Java collections:

- PriorityQueue for future events.
- ArrayDeque for the FIFO customer queue.
- HashMap for customer lookup.
- ArrayList for employee management.

## Rationale

PriorityQueue provides efficient insertion and removal
of the next scheduled event.

ArrayDeque provides efficient FIFO operations.

HashMap provides expected constant-time customer lookup.

ArrayList supports simple employee iteration and
deterministic selection by identifier.

## Consequences

Event ordering requires an explicit comparator.

Duplicate queue validation may require a linear search.

Employee selection uses a linear search, which is
acceptable for the supported maximum of 20 employees.
