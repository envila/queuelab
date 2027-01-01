
# QueueLab — Test Plan

## 1. Testing Objectives

The testing strategy aims to ensure:

- Correct simulation behavior.
- Accurate performance metrics.
- Valid customer and employee state transitions.
- Deterministic and reproducible results.
- Reliable input validation.
- Independent simulation executions.
- Reliable API and database operations.

## 2. Testing Tools

| Tool | Purpose | Status |
|---|---|---|
| JUnit 5 | Unit and integration testing | Configured |
| Maven Surefire | Automated test execution | Configured |
| JaCoCo | Code coverage analysis | Implemented |
| MockMvc | REST API testing | Planned |
| Testcontainers | Database integration testing | Planned |
| GitHub Actions | Continuous integration | Planned |

## 3. Testing Strategy

### Unit Tests

Unit tests validate individual domain components
and their business rules independently.

### Simulation Tests

Simulation tests validate the complete simulation
engine against manually calculated reference scenarios.

### Integration Tests

Integration tests validate interactions between
the application, REST API, and persistence layers.

### End-to-End Tests

End-to-end tests validate the main user workflows
through the frontend application.

## 4. Domain Test Cases

### Customer Status

| ID | Test case |
|---|---|
| CST-001 | All customer status values are defined |

### Customer

| ID | Test case |
|---|---|
| CUS-001 | Customer starts in ARRIVING state |
| CUS-002 | Customer can join the queue |
| CUS-003 | Customer can start service directly |
| CUS-004 | Waiting customer can start service |
| CUS-005 | Customer can complete service |
| CUS-006 | Invalid state transitions are rejected |
| CUS-007 | Waiting time is calculated correctly |
| CUS-008 | Service time is calculated correctly |
| CUS-009 | Total customer time is calculated correctly |
| CUS-010 | Invalid timestamps are rejected |
| CUS-011 | Invalid customer identifiers are rejected |
| CUS-012 | Negative arrival times are rejected |
| CUS-013 | Unknown time measurements return null |

### Employee Status

| ID | Test case |
|---|---|
| EST-001 | All employee status values are defined |

### Employee

| ID | Test case |
|---|---|
| EMP-001 | Employee starts as available |
| EMP-002 | Assigning a customer makes the employee busy |
| EMP-003 | Double assignment is rejected |
| EMP-004 | Completing nonexistent service is rejected |
| EMP-005 | Completed busy intervals are accumulated |
| EMP-006 | Employee becomes available after service |
| EMP-007 | Completed customer count is updated |
| EMP-008 | Ongoing busy intervals are included |
| EMP-009 | Invalid employee identifiers are rejected |
| EMP-010 | Null customers are rejected |
| EMP-011 | Service before customer arrival is rejected |
| EMP-012 | Service completion before start is rejected |
| EMP-013 | Customers already in service cannot be assigned |
| EMP-014 | Invalid busy time queries are rejected |

### Simulation Configuration

| ID | Test case |
|---|---|
| CFG-001 | Valid configuration is accepted |
| CFG-002 | Minimum supported values are accepted |
| CFG-003 | Maximum supported values are accepted |
| CFG-004 | Employee count below minimum is rejected |
| CFG-005 | Employee count above maximum is rejected |
| CFG-006 | Arrival rate below minimum is rejected |
| CFG-007 | Arrival rate above maximum is rejected |
| CFG-008 | Service time below minimum is rejected |
| CFG-009 | Service time above maximum is rejected |
| CFG-010 | Non-positive simulation duration is rejected |
| CFG-011 | Simulation duration above maximum is rejected |
| CFG-012 | Identical configurations are equal |
| CFG-013 | Different configurations are unequal |

### Event Type

| ID | Test case |
|---|---|
| ETP-001 | All supported event types are defined |

### Simulation Event

| ID | Test case |
|---|---|
| EVT-001 | Customer arrival event can be created |
| EVT-002 | Service completion event can be created |
| EVT-003 | Negative timestamps are rejected |
| EVT-004 | Null event types are rejected |
| EVT-005 | Invalid customer identifiers are rejected |
| EVT-006 | Negative sequence numbers are rejected |
| EVT-007 | Arrival events cannot have assigned employees |
| EVT-008 | Completion events require an employee |
| EVT-009 | Invalid employee identifiers are rejected |
| EVT-010 | Events are ordered chronologically |
| EVT-011 | Completion takes priority over simultaneous arrival |
| EVT-012 | Sequence numbers resolve ordering ties |
| EVT-013 | PriorityQueue extracts events in deterministic order |
| EVT-014 | Identical events are equal |

### Customer Queue

| ID | Test case |
|---|---|
| QUE-001 | New queue is empty |
| QUE-002 | Customers can be enqueued |
| QUE-003 | Customers are dequeued in FIFO order |
| QUE-004 | Peek does not remove a customer |
| QUE-005 | Queue size is updated correctly |
| QUE-006 | Empty queue returns null on dequeue |
| QUE-007 | Duplicate customers are rejected |
| QUE-008 | Null customers are rejected |
| QUE-009 | Different customer objects with the same ID are rejected |
| QUE-010 | Queue can be reused after becoming empty |

The queue test identifiers reflect the implemented test suite.
The original empty-dequeue and null-input cases were retained
and renumbered to QUE-006 and QUE-008 respectively.

### Simulation Metrics

| ID | Test case |
|---|---|
| MET-001 | Metrics start with empty counters |
| MET-002 | Customer arrivals are recorded |
| MET-003 | Started services are recorded |
| MET-004 | Completed services are recorded |
| MET-005 | Average waiting time is calculated correctly |
| MET-006 | Maximum waiting time is tracked |
| MET-007 | Decimal waiting time precision is preserved |
| MET-008 | Waiting times are null without started services |
| MET-009 | Immediate service produces zero waiting time |
| MET-010 | Maximum queue length is tracked |
| MET-011 | Pending customers are calculated correctly |
| MET-012 | Employee utilization is calculated correctly |
| MET-013 | Utilization supports zero and full capacity |
| MET-014 | Hourly throughput is calculated correctly |
| MET-015 | Throughput is zero without completed services |
| MET-016 | Negative waiting times are rejected |
| MET-017 | Started services cannot exceed arrivals |
| MET-018 | Completed services cannot exceed started services |
| MET-019 | Negative queue lengths are rejected |
| MET-020 | Invalid calculation parameters are rejected |

### Simulation Result

| ID | Test case |
|---|---|
| RES-001 | Valid simulation results can be created |
| RES-002 | Identical results have equal values and hash codes |
| RES-003 | Different results are not equal |
| RES-004 | Null configurations are rejected |
| RES-005 | Negative customer counters are rejected |
| RES-006 | Completions cannot exceed arrivals |
| RES-007 | Inconsistent pending customer counts are rejected |
| RES-008 | Unknown waiting time metrics are accepted |
| RES-009 | Partially unknown waiting time metrics are rejected |
| RES-010 | Negative waiting times are rejected |
| RES-011 | Average waiting time cannot exceed maximum waiting time |
| RES-012 | Completed services require waiting time metrics |
| RES-013 | Employee utilization boundaries are validated |
| RES-014 | Invalid maximum queue lengths are rejected |
| RES-015 | Negative throughput is rejected |
| RES-016 | NaN and infinite metric values are rejected |
| RES-017 | Waiting times are accepted without completed services |

### Simulation Engine

| ID | Test | Status |
| --- | --- | --- |
| QL-001 | Reference simulation scenario | Passed |
| QL-002 | Sufficient employee capacity | Passed |
| QL-003 | Balanced arrival and service capacity | Passed |
| QL-004 | Completion exactly at the horizon | Passed |
| QL-005 | Arrival exclusion at the horizon | Passed |
| QL-006 | Multiple simultaneous service completions | Deferred |
| QL-007 | Partial busy time for unfinished services | Passed |
| QL-008 | Deterministic simulation results | Passed |
| QL-009 | Null configuration rejection | Passed |
| QL-010 | Maximum simulation configuration | Passed |
| QL-011 | Fractional arrival intervals | Passed |
| QL-011B | Exact arrival boundary | Passed |
| QL-012 | Independent sequential executions | Passed |
| ENG-011 | Minimum simulation duration | Passed |
| ENG-012 | No new service at the horizon | Passed |
| ENG-013 | Invariants across 36 configurations | Passed |

QL-006 is deferred to the variable simulation milestone.
Regular arrivals and fixed service durations do not naturally
produce multiple simultaneous service completions in the
current model. Event comparator tests cover event ordering,
but full engine-level validation remains pending.

The engine test suite contains 15 automated test methods.

## 5. Simulation Reference Scenarios

| ID | Scenario |
|---|---|
| QL-001 | Baseline overloaded queue |
| QL-002 | Sufficient staffing and zero waiting time |
| QL-003 | Balanced arrival and service capacity |
| QL-004 | Service completion at simulation boundary |
| QL-005 | Arrival at simulation boundary is excluded |
| QL-006 | Simultaneous service completions |
| QL-007 | Incomplete service and partial busy interval |
| QL-008 | Deterministic execution |
| QL-009 | Invalid simulation configuration |
| QL-010 | Maximum supported configuration |
| QL-011 | Fractional arrival intervals |
| QL-012 | Independent simulation executions |

## 6. Expected Reference Results

### Scenario Configuration

Service time and duration are expressed in minutes.

| Scenario | Employees | Arrivals/hour | Service | Duration |
|---|---:|---:|---:|---:|
| QL-001 | 1 | 30 | 3 | 10 |
| QL-002 | 2 | 30 | 2 | 60 |
| QL-003 | 4 | 60 | 4 | 60 |
| QL-004 | 1 | 4 | 15 | 15 |
| QL-007 | 1 | 1 | 30 | 15 |

### Expected Results

Waiting times are expressed in minutes.
Utilization is expressed as a percentage.
Throughput is expressed in customers per hour.

| Metric | QL-001 | QL-002 | QL-003 | QL-004 | QL-007 |
|---|---:|---:|---:|---:|---:|
| Total customers | 5 | 30 | 60 | 1 | 1 |
| Customers served | 3 | 30 | 57 | 1 | 0 |
| Average waiting | 1.5 | 0 | 0 | 0 | 0 |
| Maximum waiting | 3 | 0 | 0 | 0 | 0 |
| Utilization | 100 | 50 | 97.5 | 100 | 100 |
| Maximum queue | 2 | 0 | 0 | 0 | 0 |
| Pending customers | 2 | 0 | 3 | 0 | 1 |
| Throughput | 18 | 30 | 57 | 4 | 0 |

These values are manually calculated expectations,
not actual simulation execution results.

## 7. Engine Invariants

| ID | Condition |
|---|---|
| ENG-001 | Simulation clock never moves backwards |
| ENG-002 | Events are processed chronologically |
| ENG-003 | Employees cannot serve multiple customers |
| ENG-004 | Customers cannot have multiple assigned employees |
| ENG-005 | Queue length is never negative |
| ENG-006 | Completed customers never exceed arrivals |
| ENG-007 | Utilization remains between 0 and 100 percent |
| ENG-008 | Identical deterministic inputs produce identical results |
| ENG-009 | Simulation executions do not share mutable state |
| ENG-010 | Simulation boundary rules are respected |

## 8. API Integration Tests

| ID | Test case |
|---|---|
| API-001 | Execute valid simulation |
| API-002 | Reject invalid configuration |
| API-003 | Reject missing required fields |
| API-004 | Save simulation and results |
| API-005 | Retrieve existing simulation |
| API-006 | Return 404 for nonexistent simulation |
| API-007 | Retrieve paginated simulation history |
| API-008 | Delete simulation and associated results |
| API-009 | Export simulation results as CSV |
| API-010 | Execute unsaved simulation without database writes |

## 9. Database Integration Tests

| ID | Test case |
|---|---|
| DB-001 | Database migrations execute successfully |
| DB-002 | Database constraints preserve data integrity |
| DB-003 | Failed transactions are rolled back |
| DB-004 | Saved data survives application restart |

## 10. Code Coverage Targets

| Component | Target line coverage |
|---|---:|
| Simulation core | 90% |
| Backend application | 80% |

Coverage targets are quality indicators rather than
guarantees of software correctness.

Critical business rules and boundary conditions
must be tested regardless of coverage percentages.

## 11. Test Conventions

- Use descriptive test method names.
- Follow the Arrange, Act, Assert pattern.
- Keep tests independent.
- Avoid real-time delays.
- Use deterministic inputs whenever possible.
- Use explicit tolerances for floating-point comparisons.
- Add regression tests when defects are identified.

## 12. Running Tests

From the repository root:

    mvn -f backend/pom.xml test

To perform a clean build and execute tests:

    mvn -f backend/pom.xml clean verify

## 13. Continuous Integration

Future GitHub Actions workflows will automatically
build the project and execute automated tests.

Failing tests must be investigated before merging
changes into the main branch.

## 14. Defect Management

Each relevant defect should document:

- Unique identifier.
- Description.
- Steps to reproduce.
- Expected behavior.
- Actual behavior.
- Root cause.
- Resolution.
- Regression test, when applicable.

## 15. Release Acceptance Criteria

- All implemented automated tests pass.
- Reference simulation results match expected values.
- Critical business rules are verified.
- No unresolved critical defects remain.
- The project builds successfully from a clean checkout.
- Integration tests pass for implemented infrastructure.

## 16. Initial Test Baseline

Date: 2026-12-22

| Test class | Passed | Failed | Errors |
|---|---:|---:|---:|
| CustomerStatusTest | 1 | 0 | 0 |

The initial test verifies the customer status enumeration
and confirms that the automated testing infrastructure
is operational.

Business logic tests will be added progressively.

## 17. Simulation Core Baseline (2026-12-30)

Date: 2026-12-30

Version: 0.1.0-SNAPSHOT

| Test class | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| CustomerStatusTest | 1 | 0 | 0 | 0 |
| CustomerTest | 13 | 0 | 0 | 0 |
| EmployeeStatusTest | 1 | 0 | 0 | 0 |
| EmployeeTest | 14 | 0 | 0 | 0 |
| SimulationConfigTest | 13 | 0 | 0 | 0 |
| EventTypeTest | 1 | 0 | 0 | 0 |
| SimulationEventTest | 14 | 0 | 0 | 0 |
| CustomerQueueTest | 10 | 0 | 0 | 0 |
| SimulationMetricsTest | 20 | 0 | 0 | 0 |
| SimulationResultTest | 17 | 0 | 0 | 0 |
| SimulationEngineTest | 15 | 0 | 0 | 0 |
| **Total** | **119** | **0** | **0** | **0** |

### Verified Build

- Java release: 21
- Build command: `mvn -f backend/pom.xml clean verify`
- Build result: SUCCESS
- Build duration: 4.510 seconds
- Production source files: 11
- Test source files: 11

### Completed Validation

- Integrated calculation of all eight performance indicators.
- Immutable simulation results and structural validation.
- Deterministic simulation engine execution.
- Reference scenario QL-001 verified manually and automatically.
- Simulation horizon and arrival boundary verification.
- Maximum configuration with 2,400 customer arrivals.
- Deterministic and independent sequential executions.
- Core invariant checks across 36 configurations.
- JaCoCo coverage measurement and uncovered code analysis.
- Initial line coverage objective achieved: 96.48%.
- Initial branch coverage objective achieved: 89.79%.
- Coverage baseline documented in code-coverage.md.

### Remaining Validation

- Full engine-level validation of simultaneous service
  completions (QL-006), deferred to v0.2.0.
- Final integrated validation of the deterministic core.
- Command-line interface validation (completed on 2027-01-01; see Section 19).
- Clean checkout reproducibility verification.
- API, database, and frontend integration testing.

Passing all implemented unit tests does not establish
complete simulation correctness or full code coverage.


## 18. CLI Test Cases

| ID | Test Case | Status |
|---|---|---|
| CLI-001 | Application header | Passed |
| CLI-002 | All eight reference scenario metrics | Passed |
| CLI-003 | Non-numeric integer input | Passed |
| CLI-004 | Invalid employee count | Passed |
| CLI-005 | Invalid arrival rate | Passed |
| CLI-006 | Decimal service duration | Passed |
| CLI-007 | Invalid service duration | Passed |
| CLI-008 | Non-finite service duration | Passed |
| CLI-009 | Invalid simulation duration | Passed |
| CLI-010 | Invalid confirmation | Passed |
| CLI-011 | Consecutive independent simulations | Passed |
| CLI-012 | Uppercase confirmation | Passed |
| CLI-013 | Empty input | Passed |
| CLI-014 | Incomplete configuration | Passed |
| CLI-015 | End of input after simulation | Passed |
| CLI-016 | Congested scenario metrics | Passed |

## 19. Release Test Baseline (2027-01-01)

| Component | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Simulation Core | 119 | 0 | 0 | 0 |
| QueueLab CLI | 16 | 0 | 0 | 0 |
| **Total** | **135** | **0** | **0** | **0** |

### Executable JAR Validation

| ID | Scenario | Status |
|---|---|---|
| MAN-CLI-001 | Normal reference scenario QL-002 | Passed |
| MAN-CLI-002 | Congested scenario | Passed |
| MAN-CLI-003 | Invalid input recovery | Passed |
| MAN-CLI-004 | Consecutive independent simulations | Passed |

### Remaining Validation

- Complete v0.1.0 release acceptance.
- Validate simultaneous service completions in v0.2.0.
- Implement future API, database, and frontend tests.


## 20. Independent Repository Validation

- Date: 2027-01-01.
- Validated commit: 5f66c51.
- Java version: 21.
- Production classes: 12.
- Test classes: 12.
- Automated tests: 135.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- Build result: SUCCESS.
- Build duration: 5.309 seconds.
- JaCoCo CSV comparison: identical.
- Executable JAR reference scenario: passed.
- Original and cloned working trees: clean.
- QL-DEV-011: resolved in the current environment.

The independent clone used the same Java installation,
Maven installation, and local dependency cache.

Final verification of the release-version artifact
is performed before publishing the Git tag.


## 21. Random Time Generator Validation

Date: 2027-01-01.

Development version: 0.2.0-SNAPSHOT.

### Arrival Time Generator

| Test ID | Description | Status |
|---|---|---|
| ARR-001 | Arrival rate below minimum | Passed |
| ARR-002 | Arrival rate above maximum | Passed |
| ARR-003 | Boundary arrival rates | Passed |
| ARR-004 | Positive generated intervals | Passed |
| ARR-005 | Same seed reproducibility | Passed |
| ARR-006 | Different seed sequences | Passed |
| ARR-007 | Interval variability | Passed |
| ARR-008 | Statistical mean within 2% | Passed |
| ARR-009 | Independent generator state | Passed |

### Service Time Generator

| Test ID | Description | Status |
|---|---|---|
| SRV-001 | Mean below minimum | Passed |
| SRV-002 | Mean above maximum | Passed |
| SRV-003 | Negative variation | Passed |
| SRV-004 | Variation above maximum | Passed |
| SRV-005 | Boundary values | Passed |
| SRV-006 | Constant service at zero variation | Passed |
| SRV-007 | Generated duration bounds | Passed |
| SRV-008 | Same seed reproducibility | Passed |
| SRV-009 | Different seed sequences | Passed |
| SRV-010 | Service duration variability | Passed |
| SRV-011 | Statistical mean within 1% | Passed |
| SRV-012 | Independent arrival and service states | Passed |

### Current Development Baseline

| Component | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| v0.1.0 baseline | 135 | 0 | 0 | 0 |
| Arrival generator | 9 | 0 | 0 | 0 |
| Service generator | 12 | 0 | 0 | 0 |
| Total | 156 | 0 | 0 | 0 |

Both generators achieved 100% instruction, line,
branch, and method coverage.

Clean build duration: 5.143 seconds.

Engine integration and end-to-end variable simulation
validation remain pending.


## 22. Variable Simulation Configuration Validation

Date: 2027-01-01.

Development version: 0.2.0-SNAPSHOT.

| Test ID | Description | Status |
|---|---|---|
| CFG-V001 | Legacy constructor compatibility | Passed |
| CFG-V002 | Valid variable configuration | Passed |
| CFG-V003 | Null simulation mode | Passed |
| CFG-V004 | Negative service variation | Passed |
| CFG-V005 | Variation above maximum | Passed |
| CFG-V006 | Deterministic variation rejection | Passed |
| CFG-V007 | Zero service variation | Passed |
| CFG-V008 | Maximum service variation | Passed |
| CFG-V009 | Full long seed range | Passed |
| CFG-V010 | Configuration equality | Passed |

### Current Development Baseline

| Component | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| v0.1.0 baseline | 135 | 0 | 0 | 0 |
| Arrival generator | 9 | 0 | 0 | 0 |
| Service generator | 12 | 0 | 0 | 0 |
| Variable configuration | 10 | 0 | 0 | 0 |
| Total | 166 | 0 | 0 | 0 |

SimulationConfig achieved 100% instruction, line,
branch, and method coverage.

Clean build duration: 4.946 seconds.

Variable configuration is implemented and validated.
Engine integration remains pending.


## 23. Variable Simulation Engine Validation

Date: 2027-01-01.

Development version: 0.2.0-SNAPSHOT.

| Test ID | Description | Status |
|---|---|---|
| VAR-001 | Same-seed reproducibility | Passed |
| VAR-002 | Different-seed metric variation | Passed |
| VAR-003 | Random state reset between runs | Passed |
| VAR-004 | Seed 42 regression reference | Passed |
| VAR-005 | Customer conservation across 100 seeds | Passed |
| VAR-006 | Metric bounds across 100 seeds | Passed |
| VAR-007 | Arrival count independent of staffing | Passed |
| VAR-008 | Variable arrivals with fixed services | Passed |
| VAR-009 | Minimum simulation horizon | Passed |
| VAR-010 | Isolation between simulation modes | Passed |

### Seed 42 Regression Reference

Configuration:

- Employees: 2.
- Arrival rate: 30 customers per hour.
- Mean service duration: 180000 ms.
- Simulation duration: 3600000 ms.
- Mode: VARIABLE.
- Seed: 42.
- Service variation: 30%.

| Metric | Observed value |
|---|---:|
| Total customers | 29 |
| Customers served | 28 |
| Average waiting time (ms) | 73516.24137931035 |
| Maximum waiting time (ms) | 291693 |
| Employee utilization (%) | 73.01554166666666 |
| Maximum queue length | 3 |
| Pending customers | 1 |
| Throughput (customers/hour) | 28.0 |

The reference was obtained through JShell and reproduced
with independent engine instances.

This is a regression reference, not an independently
calculated mathematical validation.

### Development Test Baseline

| Component | Tests |
|---|---:|
| v0.1.0 baseline | 135 |
| Random time generators | 21 |
| Variable configuration | 10 |
| Variable engine integration | 10 |
| Total | 176 |

Failures: 0. Errors: 0. Skipped: 0.

### Global Code Coverage

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 2206 | 2286 | 96.50% |
| Branches | 277 | 303 | 91.42% |
| Lines | 525 | 543 | 96.69% |
| Methods | 82 | 83 | 98.80% |

### Remaining Validation

- Individual arrival and service duration equivalence
  across staffing scenarios.
- Independent mathematical reference validation.
- Event history and temporal metrics.
- Variable mode support in the command-line application.
- Simultaneous completion scenario QL-006.


## 24. Simulation History Model Validation

Date: 2027-01-01.

Development version: 0.2.0-SNAPSHOT.

| Test ID | Description | Status |
|---|---|---|
| HIST-001 | Supported event types | Passed |
| HIST-002 | Simulation start | Passed |
| HIST-003 | Customer arrival | Passed |
| HIST-004 | Customer queued | Passed |
| HIST-005 | Service start | Passed |
| HIST-006 | Service completion | Passed |
| HIST-007 | Simulation end | Passed |
| HIST-008 | Negative timestamp rejection | Passed |
| HIST-009 | Null event type rejection | Passed |
| HIST-010 | Negative sequence rejection | Passed |
| HIST-011 | Invalid customer ID rejection | Passed |
| HIST-012 | Invalid employee ID rejection | Passed |
| HIST-013 | Boundary event customer rejection | Passed |
| HIST-014 | Boundary event employee rejection | Passed |
| HIST-015 | Missing customer ID rejection | Passed |
| HIST-016 | Customer event employee rejection | Passed |
| HIST-017 | Service event missing customer rejection | Passed |
| HIST-018 | Service event missing employee rejection | Passed |
| HIST-019 | Invalid simulation start time rejection | Passed |
| HIST-020 | Record value equality | Passed |

### Test Baseline

- Previous baseline: 176 tests.
- History model: 20 tests.
- Total: 196 tests.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- Production classes: 17.
- Test classes: 18.
- Clean Maven verification: 5.175 seconds.

### History Model Coverage

- Instructions: 100%.
- Lines: 100%.
- Branches: 97.06%.
- Methods: 100%.

### Global Code Coverage

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instruction | 2354 | 2434 | 96.71% |
| Branch | 310 | 337 | 91.99% |
| Line | 553 | 571 | 96.85% |
| Method | 84 | 85 | 98.82% |


### Remaining Validation

- History recorder and chronological consistency.
- Sequence uniqueness and ordering.
- Simulation boundary validation.
- Engine integration in both simulation modes.
- History immutability and reproducibility.
- Replay consistency with aggregate metrics.
- History resource limits.


## 25. Simulation History Recorder Validation

Date: 2027-01-01.

Development version: 0.2.0-SNAPSHOT.

| Test ID | Description | Status |
|---|---|---|
| REC-001 | Non-positive duration rejection | Passed |
| REC-002 | Initial empty history | Passed |
| REC-003 | Simulation start | Passed |
| REC-004 | Duplicate start rejection | Passed |
| REC-005 | Recording before start rejection | Passed |
| REC-006 | Finish before start rejection | Passed |
| REC-007 | Customer arrival recording | Passed |
| REC-008 | Customer queue recording | Passed |
| REC-009 | Service start recording | Passed |
| REC-010 | Service completion recording | Passed |
| REC-011 | Consecutive sequence numbers | Passed |
| REC-012 | Simultaneous event ordering | Passed |
| REC-013 | Chronological order validation | Passed |
| REC-014 | Horizon overflow rejection | Passed |
| REC-015 | Completion at horizon | Passed |
| REC-016 | Non-completion rejection at horizon | Passed |
| REC-017 | Manual start event rejection | Passed |
| REC-018 | Manual end event rejection | Passed |
| REC-019 | Finish at configured horizon | Passed |
| REC-020 | Duplicate finish rejection | Passed |
| REC-021 | Recording after finish rejection | Passed |
| REC-022 | Immutable event list | Passed |
| REC-023 | Independent history snapshots | Passed |
| REC-024 | State preservation after invalid events | Passed |

### Test Baseline

- Previous baseline: 196 tests.
- History recorder: 24 tests.
- Total: 220 tests.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- Production classes: 18.
- Test classes: 19.
- Clean Maven verification: 6.139 seconds.

### History Recorder Coverage

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 157 | 157 | 100% |
| Branches | 22 | 22 | 100% |
| Lines | 39 | 39 | 100% |
| Methods | 9 | 9 | 100% |

### Global Code Coverage

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instruction | 2511 | 2591 | 96.91% |
| Branch | 332 | 359 | 92.48% |
| Line | 592 | 610 | 97.05% |
| Method | 93 | 94 | 98.94% |


### Remaining Validation

- Integration with the simulation engine.
- History consistency with customer and employee lifecycles.
- Reproducible histories in both simulation modes.
- Replay consistency with aggregate metrics.
- Temporal metric derivation.
- History memory and resource limits.

The recorder validates chronological and structural
consistency. It does not independently validate the
complete business lifecycle of each customer.
