package io.github.envila.queuelab.core.history;

/**
 * Immutable record of an occurrence during a simulation.
 *
 * History events describe what happened rather than
 * scheduling future actions in the simulation engine.
 */
public record SimulationHistoryEvent(
    long timestamp,
    SimulationHistoryEventType type,
    Long customerId,
    Integer employeeId,
    long sequenceNumber
) {

    public SimulationHistoryEvent {

        if (timestamp < 0) {
            throw new IllegalArgumentException(
                "History event timestamp cannot be negative."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                "History event type cannot be null."
            );
        }

        if (sequenceNumber < 0) {
            throw new IllegalArgumentException(
                "History event sequence cannot be negative."
            );
        }

        if (customerId != null && customerId <= 0) {
            throw new IllegalArgumentException(
                "Customer ID must be positive."
            );
        }

        if (employeeId != null && employeeId <= 0) {
            throw new IllegalArgumentException(
                "Employee ID must be positive."
            );
        }

        switch (type) {

            case SIMULATION_STARTED, SIMULATION_ENDED -> {
                if (customerId != null || employeeId != null) {
                    throw new IllegalArgumentException(
                        "Simulation boundary events cannot have customer or employee IDs."
                    );
                }
            }

            case CUSTOMER_ARRIVED, CUSTOMER_QUEUED -> {
                if (customerId == null || employeeId != null) {
                    throw new IllegalArgumentException(
                        "Customer events require a customer ID and no employee ID."
                    );
                }
            }

            case SERVICE_STARTED, SERVICE_COMPLETED -> {
                if (customerId == null || employeeId == null) {
                    throw new IllegalArgumentException(
                        "Service events require customer and employee IDs."
                    );
                }
            }
        }

        if (type == SimulationHistoryEventType.SIMULATION_STARTED
                && timestamp != 0) {
            throw new IllegalArgumentException(
                "Simulation start must occur at timestamp zero."
            );
        }
    }
}
