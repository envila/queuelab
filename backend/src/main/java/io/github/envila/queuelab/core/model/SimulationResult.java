package io.github.envila.queuelab.core.model;

public record SimulationResult(
    SimulationConfig configuration,
    int totalCustomers,
    int customersServed,
    Double averageWaitingTimeMs,
    Long maximumWaitingTimeMs,
    double employeeUtilization,
    int maximumQueueLength,
    int pendingCustomers,
    double throughput
) {

    public SimulationResult {
        if (configuration == null) {
            throw new IllegalArgumentException(
                "Simulation configuration cannot be null."
            );
        }

        if (totalCustomers < 0
                || customersServed < 0
                || customersServed > totalCustomers) {
            throw new IllegalArgumentException(
                "Customer counters are inconsistent."
            );
        }

        if (pendingCustomers != totalCustomers - customersServed) {
            throw new IllegalArgumentException(
                "Pending customers must equal arrivals minus completions."
            );
        }

        if ((averageWaitingTimeMs == null)
                != (maximumWaitingTimeMs == null)) {
            throw new IllegalArgumentException(
                "Waiting time metrics must both be present or absent."
            );
        }

        if (averageWaitingTimeMs != null) {
            if (!Double.isFinite(averageWaitingTimeMs)
                    || averageWaitingTimeMs < 0
                    || maximumWaitingTimeMs < 0
                    || averageWaitingTimeMs > maximumWaitingTimeMs) {
                throw new IllegalArgumentException(
                    "Waiting time metrics are inconsistent."
                );
            }
        }

        if (customersServed > 0 && averageWaitingTimeMs == null) {
            throw new IllegalArgumentException(
                "Completed services require waiting time metrics."
            );
        }

        if (!Double.isFinite(employeeUtilization)
                || employeeUtilization < 0
                || employeeUtilization > 100) {
            throw new IllegalArgumentException(
                "Employee utilization must be between 0 and 100."
            );
        }

        if (maximumQueueLength < 0
                || maximumQueueLength > totalCustomers) {
            throw new IllegalArgumentException(
                "Maximum queue length is invalid."
            );
        }

        if (!Double.isFinite(throughput) || throughput < 0) {
            throw new IllegalArgumentException(
                "Throughput must be finite and non-negative."
            );
        }
    }
}
