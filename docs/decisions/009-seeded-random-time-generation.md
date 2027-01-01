# ADR-009: Seeded Random Time Generation

- Status: Accepted
- Date: 2027-01-01

## Context

QueueLab v0.1.0 uses fixed customer arrival intervals
and fixed service durations.

Real retail environments exhibit variability in both
customer demand and service duration.

The simulation must support this variability while
remaining reproducible and suitable for scenario comparison.

## Decision

Introduce two independent time generators:

- ArrivalTimeGenerator.
- ServiceTimeGenerator.

Both generators use Java SplittableRandom with an
explicit long seed and require no external dependencies.

### Customer Arrivals

Interarrival intervals follow an exponential distribution.

The theoretical mean interval is calculated as:

    meanIntervalMs = 3600000 / arrivalRate

Generated intervals are rounded to milliseconds,
with a minimum interval of one millisecond.

The configured arrival rate represents an expected
average rather than an exact customer count.

### Service Durations

Service durations follow a bounded uniform distribution
around a configured mean.

The variation percentage ranges from 0 to 50.

The theoretical bounds are:

    minimum = mean * (1 - variation / 100)
    maximum = mean * (1 + variation / 100)

Zero variation produces a constant service duration.

The configured mean must remain between 30 seconds
and 30 minutes. Individual generated durations may
extend beyond these configuration limits.

### Reproducibility

Arrival and service generators maintain separate
random states.

The simulation engine will initialize both generators
for each independent simulation run.

Seed derivation and customer-level service duration
assignment will be defined during engine integration.

## Alternatives Considered

- A shared random generator for all simulation events.
- External statistical libraries.
- Normally distributed service durations.
- Unseeded random number generation.

## Consequences

### Benefits

- Reproducible simulation inputs.
- More realistic customer arrival patterns.
- Configurable service variability.
- Independent random state management.
- No additional runtime dependencies.

### Limitations

- Exponential interarrival times assume independent
  arrivals with a constant underlying rate.
- Uniform service durations are a simplified model.
- Statistical tests do not establish complete
  distributional correctness.
- Exact cross-environment reproducibility has not
  yet been verified.

## Implementation Status

Both generators are implemented and independently tested.

SimulationConfig now supports deterministic and variable
modes, an explicit seed, and service variation.

The original four-parameter constructor remains supported
and defaults to deterministic mode.

Variable mode accepts zero service variation.
Deterministic mode requires zero service variation.

SimulationEngine integration is implemented and validated.

Two generator seeds are derived from the configured seed
using SplittableRandom.nextLong().

Service durations are generated at customer arrival and
stored temporarily by customer ID until service begins.

The first customer arrives at simulation time zero in
both simulation modes.

Command-line integration and event history remain pending.

## Verification

- Arrival generator: 9 automated tests.
- Service generator: 12 automated tests.
- Both generators: 100% JaCoCo line and branch coverage.
- Variable configuration: 10 automated tests.
- Variable engine integration: 10 automated tests.
- Full application: 176 passing automated tests.
- No failures, errors, or skipped tests.
