
# QueueLab — Simulation Model

## 1. Simulation Approach

QueueLab uses Discrete-Event Simulation (DES) to model
customer arrivals, queue activity, and employee service.

Instead of advancing time in fixed increments, the
simulation clock advances directly to the next event.

The initial implementation uses deterministic arrival
intervals, fixed service times, and a single FIFO queue.

## 2. Simulation Parameters

| Parameter | Symbol | Unit |
|---|---|---|
| Number of employees | m | Employees |
| Customer arrival rate | lambda | Customers/hour |
| Service time | s | Milliseconds |
| Simulation duration | T | Milliseconds |

All internal timestamps use integer milliseconds.

## 3. Customer Lifecycle

A customer can have four states:

- ARRIVING
- WAITING
- IN_SERVICE
- COMPLETED

Valid transitions:

- ARRIVING -> WAITING
- ARRIVING -> IN_SERVICE
- WAITING -> IN_SERVICE
- IN_SERVICE -> COMPLETED

Completed customers cannot return to a previous state.

## 4. Employee Lifecycle

An employee can have two states:

- AVAILABLE
- BUSY

An available employee becomes busy when assigned
a customer.

A busy employee becomes available when the current
service operation is completed.

An employee cannot serve multiple customers simultaneously.

## 5. Customer Arrivals

The first customer arrives at timestamp zero.

Subsequent arrival timestamps are calculated as:

    arrivalTime(i) = round(i * 3,600,000 / lambda)

Where i is the zero-based arrival index.

Each timestamp is calculated independently to avoid
accumulated rounding errors.

Customers arriving at or after the simulation duration
are excluded.

## 6. Event Calendar

The simulation supports two scheduled event types:

- CUSTOMER_ARRIVAL
- SERVICE_COMPLETION

Future events are stored in a PriorityQueue.

Events are ordered by:

1. Timestamp in ascending order.
2. Service completions before customer arrivals.
3. Event sequence number in ascending order.

Service starts are immediate consequences of event
processing rather than separately scheduled events.

## 7. Queue Management

The baseline implementation uses a single FIFO queue
backed by an ArrayDeque.

Customers are added to the end of the queue and
removed from the front.

When multiple employees are available, the employee
with the lowest identifier is selected.

Customers already waiting have priority over new arrivals.

## 8. Simulation Algorithm

    initialize simulation state
    schedule first customer arrival

    while event calendar is not empty:

        nextTime = timestamp of next event

        if nextTime > simulationDuration:
            break

        currentTime = nextTime

        process all service completions at currentTime

        if currentTime == simulationDuration:
            break

        assign waiting customers to available employees

        process all customer arrivals at currentTime

    currentTime = simulationDuration

    calculate final metrics

    return simulation result

Each simulation execution starts with independent state.

No real-time delays or sleeping threads are required.

## 9. Simulation Boundary Rules

The simulation stops at the configured duration.

- Arrivals at the final timestamp are excluded.
- Service completions at the final timestamp are included.
- New service operations cannot start at the final timestamp.
- Customers still waiting or receiving service are pending.
- Employees' ongoing busy intervals are counted up to
  the final timestamp.
- The queue is not drained after the simulation ends.

## 10. Performance Metrics

### 10.1 Total Customers

Number of customers who arrived during the simulation.

### 10.2 Customers Served

Number of customers who completed service within
the simulation duration.

### 10.3 Average Waiting Time

    waitingTime = serviceStartTime - arrivalTime

    averageWaitingTime =
        sum(waitingTimes) / customersStartedService

Only customers who started service are included,
even if their service has not yet been completed.

The result is null when no customer has started service.

### 10.4 Maximum Waiting Time

    maximumWaitingTime = max(waitingTimes)

The same inclusion criteria as average waiting time apply.

The result is null when no customer has started service.

### 10.5 Employee Utilization

    availableTime = employeeCount * simulationDuration

    utilization =
        totalEmployeeBusyTime / availableTime * 100

Ongoing service intervals are counted only up to the
simulation duration.

Utilization must remain between 0 and 100 percent.

### 10.6 Maximum Queue Length

The highest number of customers waiting simultaneously
during the simulation.

Customers receiving service are not included.

### 10.7 Pending Customers

    pendingCustomers = totalCustomers - customersServed

Pending customers include both waiting customers
and customers currently receiving service.

### 10.8 Throughput

    throughput =
        customersServed * 3,600,000 / simulationDuration

The result represents completed services per simulated hour.

## 11. Theoretical Service Capacity

The theoretical service capacity is:

    capacity = employeeCount * 3,600,000 / serviceTime

The offered load is:

    offeredLoad = arrivalRate / capacity

An offered load above 1 indicates that the arrival
rate exceeds the theoretical service capacity.

Offered load is not equivalent to measured employee
utilization.

These calculations support validation and interpretation
of simulation results.

## 12. Reference Scenario — QL-001

Configuration:

| Parameter | Value |
|---|---:|
| Employees | 1 |
| Customer arrivals per hour | 30 |
| Service time | 3 minutes |
| Simulation duration | 10 minutes |

Customer timeline, expressed in minutes:

| Customer | Arrival | Service start | Service completion |
|---|---:|---:|---:|
| 1 | 0 | 0 | 3 |
| 2 | 2 | 3 | 6 |
| 3 | 4 | 6 | 9 |
| 4 | 6 | 9 | Not completed |
| 5 | 8 | Not started | Not completed |

Expected results:

| Metric | Expected value |
|---|---:|
| Total customers | 5 |
| Customers served | 3 |
| Average waiting time | 1.5 minutes |
| Maximum waiting time | 3 minutes |
| Employee utilization | 100% |
| Maximum queue length | 2 |
| Pending customers | 2 |
| Throughput | 18 customers/hour |

This scenario uses a shorter duration than the public
interface permits for automated testing purposes.

## 13. Simulation Invariants

The following conditions must remain valid:

- Simulation time never moves backwards.
- Queue length is never negative.
- Customer identifiers are unique within each simulation.
- An employee serves at most one customer at a time.
- A customer is served by at most one employee at a time.
- Completed customers never exceed total arrivals.
- Employee utilization remains between 0 and 100 percent.

After processing a complete event timestamp:

    arrivals = completed + waiting + inService

## 14. Future Extensions

Future releases will introduce:

- Variable arrival intervals.
- Variable service durations.
- Seeded random number generation.
- Alternative queue strategies.
- Simulation event history.
- Time-series performance metrics.

These extensions must preserve reproducibility
and the applicable simulation invariants.
