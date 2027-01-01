package io.github.envila.queuelab.core.model;

public record SimulationConfig(
    int employeeCount,
    int arrivalRate,
    long serviceTimeMs,
    long simulationDurationMs,
    SimulationMode simulationMode,
    long seed,
    int serviceVariationPercent
) {

    public SimulationConfig(
            int employeeCount,
            int arrivalRate,
            long serviceTimeMs,
            long simulationDurationMs) {

        this(
            employeeCount,
            arrivalRate,
            serviceTimeMs,
            simulationDurationMs,
            SimulationMode.DETERMINISTIC,
            0L,
            0
        );
    }

    public SimulationConfig {

        if (employeeCount < 1 || employeeCount > 20) {
            throw new IllegalArgumentException(
                "Employee count must be between 1 and 20."
            );
        }

        if (arrivalRate < 1 || arrivalRate > 300) {
            throw new IllegalArgumentException(
                "Arrival rate must be between 1 and 300 customers per hour."
            );
        }

        if (serviceTimeMs < 30_000L || serviceTimeMs > 1_800_000L) {
            throw new IllegalArgumentException(
                "Service time must be between 30 seconds and 30 minutes."
            );
        }

        if (simulationDurationMs <= 0
                || simulationDurationMs > 28_800_000L) {
            throw new IllegalArgumentException(
                "Simulation duration must be positive and cannot exceed 8 hours."
            );
        }

        if (simulationMode == null) {
            throw new IllegalArgumentException(
                "Simulation mode must not be null."
            );
        }

        if (serviceVariationPercent < 0
                || serviceVariationPercent > 50) {
            throw new IllegalArgumentException(
                "Service variation must be between 0 and 50 percent."
            );
        }

        if (simulationMode == SimulationMode.DETERMINISTIC
                && serviceVariationPercent != 0) {
            throw new IllegalArgumentException(
                "Deterministic simulations require zero service variation."
            );
        }
    }
}
