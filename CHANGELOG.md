# Changelog

All notable changes to QueueLab will be documented
in this file.

The format is based on Keep a Changelog, and the
project follows Semantic Versioning.

## [Unreleased]

### Added

- Initial Java 21 and Maven project configuration.
- JUnit 5 automated testing infrastructure.
- Simulation core package structure.
- CustomerStatus domain enumeration.
- Initial CustomerStatus unit test.
- Product specification.
- Software architecture documentation.
- Discrete-event simulation model specification.
- Reference simulation scenarios and expected metrics.
- Automated testing plan.
- Planned REST API contract.
- Planned PostgreSQL database schema.
- Eight Architecture Decision Records.
- Project README and development roadmap.
- MIT License.
- Git ignore configuration.
- Customer domain model with encapsulated state and timestamps.
- Validated customer lifecycle transitions.
- Customer waiting, service, and total time calculations.
- Thirteen unit tests covering customer behavior and validation.
- Employee domain model and availability states.
- Customer assignment and service completion workflows.
- Employee busy time accumulation and completed customer tracking.
- Support for ongoing services at the simulation horizon.
- Fifteen unit tests covering employee states, behavior, and validation.
- Immutable simulation configuration using a Java Record.
- Validation of employee count, arrival rate, service time, and simulation duration.
- Thirteen unit tests covering configuration boundaries and value equality.

### Verified

- Successful Java compilation.
- Successful execution of the initial JUnit test.
- All fourteen unit tests pass successfully.
- Java 21 compilation and bytecode compatibility verified.
- All twenty-nine unit tests pass successfully.
- Customer and employee state coordination verified.
- Incremental compilation and clean build verified with Java 21.
- All forty-two unit tests pass successfully.
- Simulation configuration constraints and boundary values verified.

### Planned

- Customer and employee domain models.
- Simulation configuration validation.
- FIFO customer queue.
- Event scheduling and ordering.
- Performance metric calculation.
- Deterministic simulation engine.

The first official release will be v0.1.0.
