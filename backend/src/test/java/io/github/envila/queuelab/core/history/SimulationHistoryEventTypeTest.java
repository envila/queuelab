package io.github.envila.queuelab.core.history;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationHistoryEventTypeTest {

    @Test
    void definesAllExpectedHistoryEventTypes() {
        assertArrayEquals(
            new SimulationHistoryEventType[] {
                SimulationHistoryEventType.SIMULATION_STARTED,
                SimulationHistoryEventType.CUSTOMER_ARRIVED,
                SimulationHistoryEventType.CUSTOMER_QUEUED,
                SimulationHistoryEventType.SERVICE_STARTED,
                SimulationHistoryEventType.SERVICE_COMPLETED,
                SimulationHistoryEventType.SIMULATION_ENDED
            },
            SimulationHistoryEventType.values()
        );
    }
}
