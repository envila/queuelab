# Code Coverage

## Baseline

- Date: 2027-01-01
- Release baseline: v0.1.0
- Java: 21
- JaCoCo: 0.8.13
- Automated tests: 135
- Production classes: 12

## Coverage Summary

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 1929 | 2004 | 96.26% |
| Lines | 460 | 477 | 96.44% |
| Branches | 242 | 267 | 90.64% |
| Methods | 76 | 77 | 98.70% |
| Classes | 12 | 12 | 100.00% |

## Coverage by Scope

| Metric | Simulation Core | CLI | Application |
|---|---:|---:|---:|
| Instructions | 96.14% | 96.71% | 96.26% |
| Lines | 96.48% | 96.30% | 96.44% |
| Branches | 89.79% | 96.88% | 90.64% |
| Methods | 100.00% | 88.89% | 98.70% |

## Coverage Objectives

| Metric | Target | Actual (Core) | Status |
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
| QueueLabCli | 96.30% | 96.88% |
| SimulationEngine | 91.67% | 72.41% |

N/A indicates that no branches are counted.

## Uncovered Code Analysis

The current report contains 17 uncovered lines:

- SimulationEngine: 13 lines.
- QueueLabCli: 4 lines.

The engine contains defensive checks for invalid events,
timestamps, employee state, and horizon violations.

Three uncovered CLI lines belong to the main entry point,
which has been exercised through manual JAR execution.

The remaining uncovered CLI line returns N/A when a waiting
time is unavailable. This is a defensive fallback that cannot
be reached through the current valid simulation configuration.

## Engineering Decision

Defensive checks are retained for future extensions.

Private methods will not be exposed solely to increase
coverage. Reflection-based tests will not be introduced
for artificial coverage gains.

Coverage objectives remain advisory.

Core and application-wide coverage are reported separately
to preserve meaningful comparisons as the project grows.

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

Manual JAR executions are not included in the automated
JaCoCo report.

Full engine-level validation of simultaneous service
completions remains deferred to v0.2.0.

Coverage reproducibility was confirmed on 2027-01-01.

The original working copy and an independent repository
clone produced identical JaCoCo CSV reports.

Both builds used the same local Java and Maven environment.
Cross-environment verification through CI remains planned.
