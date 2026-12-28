package io.github.envila.queuelab.core.event;

import java.util.Comparator;

public record SimulationEvent(
    long timestamp,
    EventType type,
    long customerId,
    Integer employeeId,
    long sequenceNumber
) {

    public static final Comparator<SimulationEvent> PROCESSING_ORDER =
        Comparator.comparingLong(SimulationEvent::timestamp)
            .thenComparingInt(event ->
                event.type() == EventType.SERVICE_COMPLETION ? 0 : 1
            )
            .thenComparingLong(SimulationEvent::sequenceNumber);

    public SimulationEvent {

        if (timestamp < 0) {
            throw new IllegalArgumentException(
                "Event timestamp cannot be negative."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                "Event type cannot be null."
            );
        }

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                "Customer ID must be positive."
            );
        }

        if (sequenceNumber < 0) {
            throw new IllegalArgumentException(
                "Event sequence number cannot be negative."
            );
        }

        if (type == EventType.CUSTOMER_ARRIVAL
                && employeeId != null) {
            throw new IllegalArgumentException(
                "Arrival events cannot have an assigned employee."
            );
        }

        if (type == EventType.SERVICE_COMPLETION
                && (employeeId == null || employeeId <= 0)) {
            throw new IllegalArgumentException(
                "Completion events require a valid employee ID."
            );
        }
    }
}
