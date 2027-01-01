# ADR-010: Simulation Event History

## Status

Accepted.

## Date

2027-01-01.

## Context

QueueLab currently returns aggregate simulation metrics.

The future interactive dashboard requires a chronological
representation of customer arrivals, queue transitions,
service operations, and simulation boundaries.

The internal event calendar schedules future actions.
It is not designed to represent completed actions or
provide a replayable simulation history.

## Decision

Introduce a separate history model in the core.history
package.

The model consists of:

- SimulationHistoryEventType.
- SimulationHistoryEvent.

History events are immutable records containing:

- Virtual timestamp in milliseconds.
- Event type.
- Optional customer identifier.
- Optional employee identifier.
- Recording sequence number.

Supported event types:

- SIMULATION_STARTED.
- CUSTOMER_ARRIVED.
- CUSTOMER_QUEUED.
- SERVICE_STARTED.
- SERVICE_COMPLETED.
- SIMULATION_ENDED.

Identifiers must be positive when present.

Simulation boundary events cannot contain customer
or employee identifiers.

Customer arrival and queue events require a customer
identifier and no employee identifier.

Service events require both identifiers.

Simulation start must occur at timestamp zero.

The history sequence is independent of the internal
event calendar sequence.

The future history recorder must preserve actual
processing order, including events sharing a timestamp.

## Alternatives Considered

### Reuse SimulationEvent

Rejected because scheduled events and recorded events
represent different responsibilities.

### Store periodic snapshots only

Rejected as the primary representation because snapshots
may omit intermediate customer transitions.

Snapshots may still be derived from the event history
for visualization or performance optimization.

## Consequences

Positive:

- Separation of scheduling and historical recording.
- Immutable event representation.
- Support for deterministic replay.
- Foundation for temporal metrics and visualization.
- Independent validation of history event invariants.

Negative:

- Additional memory consumption.
- Additional event recording logic.
- Future validation of chronological consistency.
- Potential serialization and response-size overhead.

## Validation

- History event types: 1 automated test.
- History event model: 19 automated tests.
- Full application: 196 passing automated tests.
- History model line coverage: 100%.
- History model branch coverage: 97.06%.

## Implementation Status

The immutable history event model is implemented.

The history recorder, chronological validation,
engine integration, result exposure, temporal metrics,
and frontend replay remain pending.

Resource limits must be evaluated before exposing
unbounded history through a public API.
