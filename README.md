
# QueueLab

### Retail Queue Simulator & Staffing Analysis

![Java](https://img.shields.io/badge/Java-21-orange)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![JUnit](https://img.shields.io/badge/Testing-JUnit%205-green)
![License](https://img.shields.io/badge/License-MIT-lightgrey)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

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

**Current development version: 0.1.0-SNAPSHOT**

The project is currently in its initial development stage.

The Java development environment, Maven configuration,
domain package structure, and automated testing
infrastructure are operational.

The simulation engine and user interface are not yet
implemented.

## Planned Features

- [ ] Configurable customer arrival rates.
- [ ] Configurable employee staffing levels.
- [ ] Discrete-event simulation engine.
- [ ] FIFO customer queue management.
- [ ] Variable arrival and service durations.
- [ ] Alternative queue strategies.
- [ ] Performance metric calculation.
- [ ] Interactive simulation visualization.
- [ ] Scenario comparison.
- [ ] Simulation persistence.
- [ ] CSV export.
- [ ] Responsive web dashboard.

## Performance Metrics

QueueLab is designed to calculate eight key
performance indicators:

| Metric | Description |
|---|---|
| Total customers | Customers arriving during the simulation |
| Customers served | Completed service operations |
| Average waiting time | Mean waiting time before service |
| Maximum waiting time | Longest observed waiting time |
| Employee utilization | Percentage of available staff time used |
| Maximum queue length | Highest number of waiting customers |
| Pending customers | Customers not served before simulation ends |
| Throughput | Completed services per simulated hour |

## Technology Stack

### Currently Configured

- Java 21
- Maven
- JUnit 5
- Git and GitHub

### Planned

- Spring Boot
- Angular
- TypeScript
- PostgreSQL
- Spring Data JPA
- Flyway
- Docker
- GitHub Actions
- JaCoCo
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

The current development version does not yet provide
an executable simulation interface.

## Development Roadmap

| Version | Milestone | Status |
|---|---|---|
| v0.1.0 | Deterministic simulation core | In progress |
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
