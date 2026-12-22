# ADR-002: Discrete-Event Simulation

## Status

Accepted — 2026-12-22

## Context

QueueLab must simulate customer arrivals and service
operations without depending on real-time execution.

## Decision

Use Discrete-Event Simulation (DES) instead of
fixed time-step simulation.

## Rationale

- Time advances directly to meaningful events.
- Unnecessary time-step iterations are avoided.
- Event ordering can be controlled explicitly.
- Long simulated periods can be processed quickly.

## Consequences

The engine requires an event calendar and a virtual clock.

Simultaneous events and simulation boundaries must
follow explicitly defined processing rules.
