# Code Coverage

## Baseline

- Date: 2026-12-30
- Development version: 0.1.0-SNAPSHOT
- Java: 21
- JaCoCo: 0.8.13

## Coverage Summary

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 1518 | 1579 | 96.14% |
| Lines | 356 | 369 | 96.48% |
| Branches | 211 | 235 | 89.79% |
| Methods | 68 | 68 | 100.00% |
| Classes | 11 | 11 | 100.00% |

## Coverage Objectives

| Metric | Target | Actual | Status |
|---|---:|---:|---|
| Line coverage | 90% | 96.48% | Achieved |
| Branch coverage | 80% | 89.79% | Achieved |

## Component Coverage

| Component | Line Coverage | Branch Coverage |
|---|---:|---:|
| SimulationConfig | 100.00% | 100.00% |
| SimulationResult | 100.00% | 100.00% |
| CustomerStatus | 100.00% | N/A |
| EmployeeStatus | 100.00% | N/A |
| Customer | 100.00% | 100.00% |
| Employee | 100.00% | 100.00% |
| EventType | 100.00% | N/A |
| SimulationEvent | 100.00% | 100.00% |
| CustomerQueue | 100.00% | 100.00% |
| SimulationMetrics | 100.00% | 100.00% |
| SimulationEngine | 91.67% | 72.41% |

N/A indicates that no branches are counted.

## Uncovered Code Analysis

The latest report contains 13 uncovered lines, all in SimulationEngine.

An earlier source-level inspection identified defensive checks for invalid events, timestamps, employee state, and simulation horizon violations.

Both supported event types are exercised by the automated tests.

Coverage figures are based on the latest clean Maven verification.

## Engineering Decision

Defensive checks are retained to protect future
simulation engine extensions.

Private methods will not be exposed solely to
increase coverage. Reflection-based tests will
not be introduced for artificial coverage gains.

Coverage objectives are currently advisory rather
than mandatory build thresholds.

## Generate Coverage Reports

Run from the repository root:

    mvn -f backend/pom.xml clean verify

Generated reports:

- backend/target/site/jacoco/index.html
- backend/target/site/jacoco/jacoco.csv
- backend/target/site/jacoco/jacoco.xml

Generated reports are excluded from version control.

## Limitations

Code coverage does not establish complete correctness.

Full engine-level validation of simultaneous service
completions remains deferred to v0.2.0.

Coverage must be reassessed when variable simulation
parameters and additional queue strategies are introduced.
