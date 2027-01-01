package io.github.envila.queuelab.core.history;

/**
 * Types of events recorded during a simulation.
 */
public enum SimulationHistoryEventType {

    SIMULATION_STARTED,
    CUSTOMER_ARRIVED,
    CUSTOMER_QUEUED,
    SERVICE_STARTED,
    SERVICE_COMPLETED,
    SIMULATION_ENDED
}
