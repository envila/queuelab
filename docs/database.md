
# QueueLab — Database Design

## 1. Overview

QueueLab uses PostgreSQL to persist simulation
configurations and calculated results.

Database integration is planned for milestone v0.4.0.

The simulation core remains independent of persistence
technologies and does not require a database to execute.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| PostgreSQL | Relational database |
| Spring Data JPA | Persistence abstraction |
| Hibernate | Object-relational mapping |
| Flyway | Database schema migrations |
| Testcontainers | Database integration testing |

## 3. Entity Relationship Model

```mermaid
erDiagram
    SIMULATIONS ||--|| SIMULATION_RESULTS : contains

    SIMULATIONS {
        UUID id PK
        VARCHAR name
        INTEGER employee_count
        INTEGER arrival_rate
        BIGINT service_time_ms
        BIGINT duration_ms
        VARCHAR engine_version
        TIMESTAMPTZ created_at
    }

    SIMULATION_RESULTS {
        UUID simulation_id PK, FK
        INTEGER total_customers
        INTEGER customers_served
        DOUBLE average_waiting_time_ms
        BIGINT maximum_waiting_time_ms
        DOUBLE employee_utilization
        INTEGER maximum_queue_length
        INTEGER pending_customers
        DOUBLE throughput
    }
```

The intended relationship is one-to-one.

The application must persist both records within
a single transaction.

## 4. Simulations Table

Stores simulation configurations and metadata.

| Column | Type | Constraints |
|---|---|---|
| id | UUID | Primary key |
| name | VARCHAR(100) | Not null |
| employee_count | INTEGER | Between 1 and 20 |
| arrival_rate | INTEGER | Between 1 and 300 |
| service_time_ms | BIGINT | Between 30000 and 1800000 |
| duration_ms | BIGINT | Between 900000 and 28800000 |
| engine_version | VARCHAR(20) | Not null |
| created_at | TIMESTAMPTZ | Not null |

All configuration fields are required.

The engine version identifies the simulation engine
version used to calculate the stored results.

## 5. Simulation Results Table

Stores calculated performance metrics.

| Column | Type | Constraints |
|---|---|---|
| simulation_id | UUID | Primary key and foreign key |
| total_customers | INTEGER | Non-negative |
| customers_served | INTEGER | Non-negative |
| average_waiting_time_ms | DOUBLE PRECISION | Nullable, non-negative |
| maximum_waiting_time_ms | BIGINT | Nullable, non-negative |
| employee_utilization | DOUBLE PRECISION | Between 0 and 100 |
| maximum_queue_length | INTEGER | Non-negative |
| pending_customers | INTEGER | Non-negative |
| throughput | DOUBLE PRECISION | Non-negative |

All metrics are required except waiting time metrics,
which may be null when no customer has started service.

## 6. Proposed SQL Schema

The following SQL represents the planned initial schema.
It has not yet been executed.

```sql
CREATE TABLE simulations (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    employee_count INTEGER NOT NULL
        CHECK (employee_count BETWEEN 1 AND 20),
    arrival_rate INTEGER NOT NULL
        CHECK (arrival_rate BETWEEN 1 AND 300),
    service_time_ms BIGINT NOT NULL
        CHECK (service_time_ms BETWEEN 30000 AND 1800000),
    duration_ms BIGINT NOT NULL
        CHECK (duration_ms BETWEEN 900000 AND 28800000),
    engine_version VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE simulation_results (
    simulation_id UUID PRIMARY KEY
        REFERENCES simulations(id) ON DELETE CASCADE,
    total_customers INTEGER NOT NULL
        CHECK (total_customers >= 0),
    customers_served INTEGER NOT NULL
        CHECK (customers_served >= 0),
    average_waiting_time_ms DOUBLE PRECISION
        CHECK (average_waiting_time_ms >= 0),
    maximum_waiting_time_ms BIGINT
        CHECK (maximum_waiting_time_ms >= 0),
    employee_utilization DOUBLE PRECISION NOT NULL
        CHECK (employee_utilization BETWEEN 0 AND 100),
    maximum_queue_length INTEGER NOT NULL
        CHECK (maximum_queue_length >= 0),
    pending_customers INTEGER NOT NULL
        CHECK (pending_customers >= 0),
    throughput DOUBLE PRECISION NOT NULL
        CHECK (throughput >= 0),
    CHECK (customers_served <= total_customers),
    CHECK (
        pending_customers =
        total_customers - customers_served
    )
);
```

## 7. Data Integrity

Database constraints provide an additional layer
of protection against invalid persisted data.

The database must enforce:

- Unique simulation identifiers.
- Valid configuration ranges.
- Non-negative performance metrics.
- Employee utilization between 0 and 100 percent.
- Completed customers not exceeding total arrivals.
- Consistency between pending and completed customers.
- Referential integrity between simulations and results.

The shared primary key prevents multiple result
records from referencing the same simulation.

The foreign key alone does not guarantee that every
simulation has a result. The application enforces
this requirement through transactional persistence.

## 8. Transaction Management

Saving a simulation involves:

1. Validating the configuration.
2. Executing the simulation engine.
3. Starting a database transaction.
4. Persisting the simulation configuration.
5. Persisting the calculated results.
6. Committing the transaction.

If persistence fails, the transaction must roll back.

Incomplete simulation records must not remain stored.

Executing a simulation without saving does not
require database writes.

## 9. Deletion Strategy

Deleting a simulation automatically deletes
its associated results through ON DELETE CASCADE.

This prevents orphaned result records.

## 10. Database Migrations

Flyway will manage versioned database migrations.

Planned initial migration files:

- V1__create_simulations_table.sql
- V2__create_simulation_results_table.sql

Future schema changes will use additional migrations.

Applied migrations must not be modified retrospectively.

## 11. Persistence Components

| Component | Responsibility |
|---|---|
| SimulationEntity | Simulation persistence model |
| SimulationResultEntity | Result persistence model |
| SimulationRepository | Database access |
| SimulationMapper | Domain and persistence mapping |

Persistence entities remain separate from the
simulation domain model.

Mapping will initially be implemented manually.

## 12. Data Types and Units

- UUID values identify saved simulations.
- BIGINT values represent integer milliseconds.
- DOUBLE PRECISION values represent decimal metrics.
- TIMESTAMPTZ values represent creation timestamps.
- Employee utilization is stored as a percentage.
- Throughput is stored as customers per hour.

Time conversion for presentation purposes belongs
to the API and frontend layers.

## 13. Privacy and Security

QueueLab does not require real customer or employee data.

The database stores simulation configurations,
aggregated metrics, and technical metadata.

Database credentials must be provided through
environment-based configuration.

Credentials must never be committed to Git.

Public deployment must prevent unauthorized
modification or deletion of stored simulations.

## 14. Future Extensions

Future releases may introduce:

- Queue strategy configuration.
- Random seeds.
- Variable arrival and service parameters.
- Simulation event history.
- Time-series performance metrics.

Schema extensions will be introduced through
versioned migrations when required.
