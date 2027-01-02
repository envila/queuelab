
# QueueLab

### Retail Queue Simulator & Staffing Analysis

[![CI](https://github.com/envila/queuelab/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/envila/queuelab/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![JUnit](https://img.shields.io/badge/Testing-JUnit%205-green)
![License](https://img.shields.io/badge/License-MIT-lightgrey)
![Status](https://img.shields.io/badge/Release-v0.1.0-green)

A discrete-event simulation tool designed to help retail
managers understand customer queues, evaluate staffing
levels, and compare operational strategies.

---

## Motivation

How many employees does a retail store need to maintain
reasonable customer waiting times?

What happens when customer demand exceeds service capacity?

QueueLab aims to answer these questions through simulation,
allowing operational decisions to be evaluated before
applying them in real business environments.

The project is inspired by my professional experience
in retail operations, customer service, and team management.

## Project Status

**Current release: v0.1.0 — Simulation Core**

QueueLab currently provides a functional deterministic
discrete-event simulation engine implemented in Java 21.

The simulation core supports configurable staffing levels,
fixed customer arrival rates, fixed service durations,
FIFO queue management, and eight performance indicators.

The core is independent of external frameworks and databases.

The reference simulation scenario has been successfully
validated against manually calculated expected results.

The REST API, database persistence, and interactive web
dashboard are planned for subsequent development milestones.

## Features and Development Status

- [x] Configurable customer arrival rates.
- [x] Configurable employee staffing levels.
- [x] Discrete-event simulation engine.
- [x] FIFO customer queue management.
- [ ] Variable arrival and service durations.
- [ ] Alternative queue strategies.
- [x] Performance metric calculation.
- [x] Interactive command-line application.
- [x] Executable Java archive (JAR).
- [ ] Interactive simulation visualization.
- [ ] Scenario comparison.
- [ ] Simulation persistence.
- [ ] CSV export.
- [ ] Responsive web dashboard.

## Performance Metrics

QueueLab calculates eight key
performance indicators:

| Metric | Description |
|---|---|
| Total customers | Customers arriving during the simulation |
| Customers served | Completed service operations |
| Average waiting time | Mean waiting time among customers who started service |
| Maximum waiting time | Longest waiting time among customers who started service |
| Employee utilization | Percentage of available staff time used |
| Maximum queue length | Highest number of waiting customers |
| Pending customers | Customers waiting or still in service at the simulation horizon |
| Throughput | Completed services per simulated hour |

## Technology Stack

### Currently Configured

- Java 21
- Maven
- JUnit 5
- JaCoCo
- Git and GitHub
- GitHub Actions

### Planned

- Spring Boot
- Angular
- TypeScript
- PostgreSQL
- Spring Data JPA
- Flyway
- Docker
- Testcontainers

## Architecture

QueueLab follows a modular monolithic architecture
with a separate frontend application.

```mermaid
flowchart TD
    A[Angular Frontend] -->|REST API| B[Spring Boot]
    B --> C[Application Service]
    C --> D[Java Simulation Core]
    C --> E[Persistence Layer]
    E --> F[(PostgreSQL)]
```

The simulation core remains independent of frameworks
and database infrastructure.

The diagram represents the target architecture.

## Getting Started

### Prerequisites

- Java Development Kit 21
- Apache Maven
- Git

### Clone the Repository

```bash
git clone https://github.com/envila/queuelab.git
cd queuelab
```

### Compile the Project

```bash
mvn -f backend/pom.xml compile
```

### Run Automated Tests

```bash
mvn -f backend/pom.xml test
```

### Perform a Clean Build

```bash
mvn -f backend/pom.xml clean verify
```

### Download QueueLab

The executable JAR is distributed through
[GitHub Releases](https://github.com/envila/queuelab/releases).

Java 21 is required. Maven is only needed when building
the application from source.

Run the downloaded file:

    java -jar queuelab-0.1.0.jar

### Run the Interactive Application

Build the executable JAR:

```bash
mvn -f backend/pom.xml clean verify
```

Launch QueueLab:

```bash
java -jar backend/target/queuelab-0.1.0.jar
```

The application prompts for:

- Number of employees (1-20).
- Customer arrivals per hour (1-300).
- Service duration in minutes (0.5-30).
- Simulation duration in minutes (15-480).

Use a decimal point for fractional service durations.

QueueLab validates input, displays all eight performance
metrics, and allows consecutive independent simulations.

Example automated input:

```bash
printf '2\n30\n2\n60\nn\n' | java -jar backend/target/queuelab-0.1.0.jar
```

### Run a Reference Simulation

The simulation engine can be executed directly using JShell.

```bash
jshell --class-path backend/target/classes
```

Enter the following Java commands:

```java
import io.github.envila.queuelab.core.engine.SimulationEngine;
import io.github.envila.queuelab.core.model.SimulationConfig;

var config = new SimulationConfig(
    1,
    30,
    180_000L,
    600_000L
);

var result = new SimulationEngine().run(config);

System.out.println(result);
```

Use `/exit` to leave JShell.

The configuration represents:

- One employee.
- Thirty customer arrivals per hour.
- Three minutes per service.
- Ten minutes of simulated operation.

The simulation core uses milliseconds internally.
This reference scenario uses a shorter duration than
the planned public interface minimum of fifteen minutes.

## Reference Simulation Results

The QL-001 reference scenario has been validated
against independently calculated expected results.

| Metric | Expected | Actual |
|---|---:|---:|
| Total customers | 5 | 5 |
| Customers served | 3 | 3 |
| Average waiting time | 1.5 min | 1.5 min |
| Maximum waiting time | 3 min | 3 min |
| Employee utilization | 100% | 100% |
| Maximum queue length | 2 | 2 |
| Pending customers | 2 | 2 |
| Throughput | 18 customers/hour | 18 customers/hour |

## Automated Testing

Latest verified development baseline: December 30, 2026.

| Validation | Result |
|---|---:|
| Automated tests | 135 |
| Passed | 135 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Simulation engine tests | 15 |
| Configurations checked by the invariant test | 36 |
| Maximum validated customer arrivals | 2,400 |
| Line coverage | 96.44% |
| Branch coverage | 90.64% |
| Method coverage | 98.70% |

The test suite covers domain state transitions,
input validation, event ordering, FIFO queue behavior,
performance indicators, simulation boundaries,
determinism, and independent sequential executions.

The latest clean Maven verification completed
successfully using Java 21.

See the [Test Plan](docs/test-plan.md) for detailed
test cases and remaining validation requirements.

The simulation core retains its previous coverage baseline.
The application-wide figures include the interactive CLI.

## Current Limitations

- Customer arrivals and service durations are deterministic.
- Only a single shared FIFO queue is supported.
- Simulation engine instances must not be shared
  between concurrent executions.
- Full engine-level validation of multiple simultaneous
  service completions remains pending.
- Coverage is measured, but not all defensive branches are exercised.
- The current user interface is command-line only.
- REST API, persistence, and web visualization
  are not yet implemented.

## Development Roadmap

| Version | Milestone | Status |
|---|---|---|
| v0.1.0 | Deterministic simulation core | Completed |
| v0.2.0 | Variable simulation parameters | Planned |
| v0.3.0 | Multiple queue strategies | Planned |
| v0.4.0 | REST API and database persistence | Planned |
| v0.5.0 | Interactive dashboard | Planned |
| v1.0.0 | Public release | Planned |

## Documentation

- [Product Specification](docs/product-specification.md)
- [Software Architecture](docs/architecture.md)
- [Simulation Model](docs/simulation-model.md)
- [Test Plan](docs/test-plan.md)
- [Code Coverage](docs/code-coverage.md)
- [REST API Contract](docs/api.md)
- [Database Design](docs/database.md)
- [Architecture Decision Records](docs/decisions/)
- [Changelog](CHANGELOG.md)

## Engineering Practices

The project emphasizes:

- Separation of concerns.
- Object-oriented domain modeling.
- Deterministic simulation algorithms.
- Appropriate data structure selection.
- Automated testing.
- Input validation.
- Documented architectural decisions.
- Incremental development.
- Reproducible builds.

## Author

**Jordi Vila Alonso**

Software development student with a professional
background in retail operations, customer service,
and team leadership.

QueueLab combines practical business experience
with software engineering and operational analysis.

GitHub: [envila](https://github.com/envila)

## License

This project is licensed under the MIT License.

See the [LICENSE](LICENSE) file for details.
