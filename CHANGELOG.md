# Changelog

All notable changes to QueueLab will be documented
in this file.

The format is based on Keep a Changelog, and the
project follows Semantic Versioning.

## [Unreleased]

### Added

- Seeded exponential interarrival time generator.
- Seeded uniform service duration generator.
- Configurable service variation between 0 and 50 percent.
- Independent random state management.
- Twenty-one automated generator tests.
- SimulationMode enumeration.
- Extended simulation configuration with mode,
  seed, and service variation.
- Backward-compatible four-parameter constructor.
- Ten automated variable configuration tests.
- Variable arrival and service generation integrated
  into SimulationEngine.
- Independent derived seeds for arrival and service streams.
- Customer service durations assigned at arrival.
- Ten automated variable engine tests.
- Separate immutable simulation history event model.
- Six supported history event types.
- Twenty automated history model tests.
- ADR-010: Simulation Event History.
- Chronological simulation history recorder.
- Automatic consecutive history sequence numbers.
- Simulation lifecycle and horizon validation.
- Immutable and independent history snapshots.
- Twenty-four automated recorder tests.
- ADR-009 documenting random time generation.

### Changed

- Development version advanced to 0.2.0-SNAPSHOT.

### Verified

- All 220 automated tests passed.
- History recorder coverage: 100% across all metrics.
- Clean Maven verification: 6.139 seconds.
- Seed 42 reference simulation reproduced successfully.
- Global instruction coverage: 96.91%.
- Global branch coverage: 92.48%.
- Global line coverage: 97.05%.
- Global method coverage: 98.94%.
- Zero failures, errors, or skipped tests.
- Both time generators achieved 100% line, branch,
  instruction, and method coverage.
- SimulationConfig achieved 100% line and branch coverage.
- Clean Maven verification completed in 4.946 seconds.

### Pending

- Integration of time generators with the simulation engine.
- Seed derivation and customer-level service assignment.
- Simulation event history.
- Command-line support for variable simulations.

## [0.1.0] - 2027-01-01

### Added

- Interactive command-line application with validated input.
- Executable JAR with a configured application entry point.
- Display of all eight simulation performance metrics.
- Support for consecutive independent simulations.
- Graceful termination when input is exhausted.
- Sixteen automated CLI tests.


- JaCoCo coverage measurement and HTML, CSV, and XML reports.
- Dedicated code coverage documentation.

- Deterministic discrete-event simulation engine.
- Virtual clock and priority-based event processing.
- Fixed-rate customer arrival scheduling without cumulative rounding.
- FIFO customer dispatch and deterministic employee assignment.
- Service completion processing and simulation horizon enforcement.
- Integrated calculation of all eight performance indicators.
- Independent sequential simulation execution.
- Fifteen automated simulation engine tests.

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
- Event types for customer arrivals and service completions.
- Immutable simulation event model using a Java Record.
- Deterministic event ordering by timestamp, event type, and sequence number.
- Event validation and employee assignment constraints.
- Fifteen unit tests covering event types, validation, and priority ordering.
- FIFO customer queue implemented using Java ArrayDeque.
- Encapsulated queue operations for customer insertion, retrieval, and removal.
- Duplicate customer detection based on unique customer identifiers.
- Ten unit tests covering FIFO behavior, queue operations, and input validation.
- Simulation metrics accumulator for all eight performance indicators.
- Waiting time calculations with decimal precision.
- Employee utilization and hourly throughput calculations.
- Defensive validation of metric inputs and service counters.
- Twenty unit tests covering mathematical accuracy and boundary conditions.
- Immutable simulation result model using a Java Record.
- Final simulation configuration and all eight performance indicators.
- Defensive validation of result consistency and numerical values.
- Seventeen unit tests covering result integrity and value equality.

### Verified

- Clean repository clone built successfully using Java 21.
- All 135 automated tests passed in the independent clone.
- JaCoCo CSV reports reproduced without differences.
- Executable JAR reproduced the reference scenario QL-002.
- Coverage reproducibility incident QL-DEV-011 closed.

- All 135 automated tests passed with no failures,
  errors, or skipped tests.
- Executable JAR validated using four manual scenarios.
- Normal and congested scenarios matched expected metrics.
- Invalid input recovery and consecutive simulations verified.
- Application-wide line coverage: 96.44%.
- Application-wide branch coverage: 90.64%.
- Application-wide instruction coverage: 96.26%.
- Application-wide method coverage: 98.70%.


- Line coverage: 96.48%.
- Branch coverage: 89.79%.
- Instruction coverage: 96.14%.
- Method coverage: 100%.
- Initial line and branch coverage objectives achieved.

- Reference scenario QL-001 reproduced successfully using JShell.
- All eight reference performance indicators matched expected values.
- Maximum configuration validated with 2,400 customer arrivals.
- Core invariants verified across 36 simulation configurations.
- Exact arrival boundary verified for fractional arrival intervals.
- All 119 automated tests passed using Java 21.
- Clean Maven verification completed successfully in 4.510 seconds.

- Successful Java compilation.
- Successful execution of the initial JUnit test.
- All fourteen unit tests pass successfully.
- Java 21 compilation and bytecode compatibility verified.
- All twenty-nine unit tests pass successfully.
- Customer and employee state coordination verified.
- Incremental compilation and clean build verified with Java 21.
- All forty-two unit tests pass successfully.
- Simulation configuration constraints and boundary values verified.
- All fifty-seven unit tests pass successfully.
- Deterministic event ordering verified using Java PriorityQueue.
- Service completion priority over simultaneous customer arrivals verified.
- All sixty-seven unit tests pass successfully.
- FIFO customer ordering and queue reuse verified.
- Duplicate customer identifiers and null inputs are correctly rejected.
- All eighty-seven unit tests pass successfully.
- All eight performance indicators verified independently.
- Invalid metric operations are rejected without corrupting accumulated data.
- All one hundred and four unit tests pass successfully.
- Simulation result consistency and boundary conditions verified.
- Waiting time metrics correctly distinguish unknown and zero values.
- Non-finite numerical values are correctly rejected.


### Known Limitations

- Deterministic customer arrivals and service durations.
- Single FIFO queue strategy.
- Command-line interface only.
- No REST API or database persistence.
- Integrated simultaneous service completion testing
  is deferred to v0.2.0.
