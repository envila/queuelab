
# QueueLab — Software Architecture

## 1. Architecture Overview

QueueLab follows a modular monolithic architecture
with a separate frontend application.

The simulation engine is implemented in pure Java
and remains independent of web frameworks, databases,
and presentation technologies.

## 2. Technology Stack

| Technology | Purpose | Status |
|---|---|---|
| Java 21 | Simulation core | Configured |
| Maven | Build and dependency management | Configured |
| JUnit 5 | Automated testing | Configured |
| Spring Boot | REST API | Planned |
| Angular | Frontend application | Planned |
| TypeScript | Frontend development | Planned |
| PostgreSQL | Data persistence | Planned |
| Flyway | Database migrations | Planned |
| Docker | Containerization | Planned |
| GitHub Actions | Continuous integration | Planned |

## 3. High-Level Architecture

```mermaid
flowchart TD
    A[Angular Frontend] -->|HTTP / JSON| B[REST Controller]
    B --> C[Application Service]
    C --> D[Simulation Engine]
    C --> E[Persistence Layer]
    E --> F[(PostgreSQL)]
```

The diagram represents the target architecture,
not the current implementation.

## 4. Architectural Layers

### Presentation Layer

Responsible for:

- Simulation configuration.
- Input validation.
- Interactive simulation playback.
- Performance metric visualization.
- Scenario comparison.
- CSV export.

### API Layer

Responsible for:

- Receiving HTTP requests.
- Validating request data.
- Converting DTOs into domain objects.
- Returning structured responses.
- Handling HTTP errors.

### Application Layer

Responsible for:

- Coordinating application use cases.
- Executing simulations.
- Managing persistence operations.
- Controlling transaction boundaries.

### Simulation Core

Responsible for:

- Managing customer and employee states.
- Scheduling simulation events.
- Processing customer queues.
- Advancing the virtual simulation clock.
- Calculating performance metrics.

The simulation core must not depend on Spring Boot,
PostgreSQL, Angular, or external infrastructure.

### Persistence Layer

Responsible for:

- Saving simulation configurations.
- Saving simulation results.
- Retrieving simulation history.
- Managing database entities and repositories.

## 5. Simulation Core Structure

| Package | Responsibility |
|---|---|
| core.model | Domain objects and configuration |
| core.event | Simulation events and event types |
| core.queue | Customer queue management |
| core.metrics | Performance metric calculation |
| core.engine | Simulation execution and coordination |

## 6. Domain Components

| Component | Responsibility |
|---|---|
| Customer | Customer lifecycle and timestamps |
| CustomerStatus | Customer lifecycle states |
| Employee | Employee availability and service activity |
| EmployeeStatus | Employee availability states |
| SimulationConfig | Immutable simulation configuration |
| SimulationEvent | Scheduled simulation event |
| EventType | Supported event types |
| CustomerQueue | FIFO customer queue |
| SimulationMetrics | Metric accumulation and calculation |
| SimulationResult | Immutable simulation output |
| SimulationEngine | Simulation execution |

## 7. Data Structures

| Structure | Usage |
|---|---|
| PriorityQueue | Future event scheduling |
| ArrayDeque | FIFO customer queue |
| HashMap | Customer lookup by identifier |
| ArrayList | Employee collection |

Data structures are selected according to their
behavior, complexity, and suitability for the
expected simulation scale.

## 8. Simulation Execution

The engine follows a discrete-event simulation model.

- Time advances directly to the next scheduled event.
- Internal timestamps use milliseconds.
- Service completions are processed before arrivals
  occurring at the same timestamp.
- Waiting customers are prioritized over new arrivals.
- Available employees are selected by ascending identifier.
- Each simulation starts with independent mutable state.
- The engine does not use real-time delays or sleeping threads.

## 9. Design Principles

- Separation of concerns.
- Single responsibility.
- Encapsulation of domain state.
- Explicit state transitions.
- Dependency independence.
- Deterministic execution.
- Testability.
- Simplicity over premature abstraction.

Design patterns will be introduced only when they
solve an actual implementation problem.

## 10. Dependency Rules

- The simulation core has no infrastructure dependencies.
- The application layer coordinates the simulation core.
- The API layer delegates business operations to the
  application layer.
- Persistence entities remain separate from domain objects.
- The frontend communicates with the backend through
  the REST API.

## 11. Concurrency and State Management

Each simulation execution owns its internal state.

Mutable simulation engine instances must not be shared
between concurrent requests.

The initial simulation engine executes events sequentially.
Parallel event processing is outside the initial scope.

## 12. Simulation Playback

The backend executes the simulation using virtual time.

A future release will expose simulation event history,
allowing the frontend to replay events at different speeds.

Pausing frontend playback does not pause backend execution.

## 13. Persistence Strategy

Simulation configurations and results will be stored
in PostgreSQL when explicitly requested by the user.

Unsaved simulations do not require database writes.

Related configuration and result records must be saved
within a single database transaction.

Database schema changes will be managed through Flyway.

## 14. Security Considerations

- No credentials or secrets committed to Git.
- No real customer or employee personal data.
- Server-side input validation.
- Controlled error responses.
- Environment-based configuration.
- Public deployment must restrict unauthorized
  persistence and deletion operations.

## 15. Architecture Decision Records

Important architectural decisions will be documented
in the docs/decisions directory.

Each record will describe its context, decision,
rationale, and consequences.
