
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
| JaCoCo | Code coverage analysis | Planned |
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

### Customer Queue

| ID | Test case |
|---|---|
| QUE-001 | New queue is empty |
| QUE-002 | Customers can be enqueued |
| QUE-003 | Customers are dequeued in FIFO order |
| QUE-004 | Peek does not remove a customer |
| QUE-005 | Empty queue returns null on dequeue |
| QUE-006 | Null customers are rejected |
| QUE-007 | Duplicate customers are rejected |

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
