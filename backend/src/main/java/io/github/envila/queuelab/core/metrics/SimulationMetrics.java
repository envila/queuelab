package io.github.envila.queuelab.core.metrics;

public class SimulationMetrics {

    private int totalCustomers;
    private int customersServed;
    private int customersStartedService;

    private long totalWaitingTime;
    private long maximumWaitingTime;

    private int maximumQueueLength;

    public SimulationMetrics() {
        this.totalCustomers = 0;
        this.customersServed = 0;
        this.customersStartedService = 0;
        this.totalWaitingTime = 0;
        this.maximumWaitingTime = 0;
        this.maximumQueueLength = 0;
    }

    public void recordArrival() {
        totalCustomers++;
    }

    public void recordServiceStart(long waitingTime) {
        if (waitingTime < 0) {
            throw new IllegalArgumentException(
                "Waiting time cannot be negative."
            );
        }

        if (customersStartedService >= totalCustomers) {
            throw new IllegalStateException(
                "Started services cannot exceed customer arrivals."
            );
        }

        customersStartedService++;
        totalWaitingTime += waitingTime;

        maximumWaitingTime = Math.max(
            maximumWaitingTime, waitingTime
        );
    }

    public void recordServiceCompletion() {
        if (customersServed >= customersStartedService) {
            throw new IllegalStateException(
                "Completed services cannot exceed started services."
            );
        }

        customersServed++;
    }

    public void recordQueueLength(int queueLength) {
        if (queueLength < 0) {
            throw new IllegalArgumentException(
                "Queue length cannot be negative."
            );
        }

        maximumQueueLength = Math.max(
            maximumQueueLength, queueLength
        );
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public int getCustomersServed() {
        return customersServed;
    }

    public int getCustomersStartedService() {
        return customersStartedService;
    }

    public Double getAverageWaitingTime() {
        if (customersStartedService == 0) {
            return null;
        }

        return (double) totalWaitingTime
            / customersStartedService;
    }

    public Long getMaximumWaitingTime() {
        if (customersStartedService == 0) {
            return null;
        }

        return maximumWaitingTime;
    }

    public int getMaximumQueueLength() {
        return maximumQueueLength;
    }

    public int getPendingCustomers() {
        return totalCustomers - customersServed;
    }

    public double calculateUtilization(
            long busyTime, long availableTime) {

        if (availableTime <= 0) {
            throw new IllegalArgumentException(
                "Available time must be positive."
            );
        }

        if (busyTime < 0 || busyTime > availableTime) {
            throw new IllegalArgumentException(
                "Busy time must be between zero and available time."
            );
        }

        return (double) busyTime / availableTime * 100.0;
    }

    public double calculateThroughput(long duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException(
                "Simulation duration must be positive."
            );
        }

        return customersServed * 3_600_000.0 / duration;
    }
}
