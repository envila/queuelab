package io.github.envila.queuelab.core.history;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static io.github.envila.queuelab.core.history.SimulationHistoryEventType.*;

class SimulationHistoryEventTest {

    @Test
    void createsSimulationStartEvent() {
        var event = new SimulationHistoryEvent(
            0L, SIMULATION_STARTED, null, null, 0L
        );

        assertEquals(0L, event.timestamp());
        assertEquals(SIMULATION_STARTED, event.type());
        assertNull(event.customerId());
        assertNull(event.employeeId());
        assertEquals(0L, event.sequenceNumber());
    }

    @Test
    void createsCustomerArrivalEvent() {
        var event = new SimulationHistoryEvent(
            1000L, CUSTOMER_ARRIVED, 1L, null, 1L
        );

        assertEquals(1000L, event.timestamp());
        assertEquals(CUSTOMER_ARRIVED, event.type());
        assertEquals(1L, event.customerId().longValue());
        assertNull(event.employeeId());
    }

    @Test
    void createsCustomerQueuedEvent() {
        var event = new SimulationHistoryEvent(
            1000L, CUSTOMER_QUEUED, 1L, null, 2L
        );

        assertEquals(CUSTOMER_QUEUED, event.type());
        assertEquals(1L, event.customerId().longValue());
        assertNull(event.employeeId());
    }

    @Test
    void createsServiceStartedEvent() {
        var event = new SimulationHistoryEvent(
            2000L, SERVICE_STARTED, 1L, 2, 3L
        );

        assertEquals(SERVICE_STARTED, event.type());
        assertEquals(1L, event.customerId().longValue());
        assertEquals(2, event.employeeId().intValue());
    }

    @Test
    void createsServiceCompletedEvent() {
        var event = new SimulationHistoryEvent(
            182000L, SERVICE_COMPLETED, 1L, 2, 4L
        );

        assertEquals(SERVICE_COMPLETED, event.type());
        assertEquals(1L, event.customerId().longValue());
        assertEquals(2, event.employeeId().intValue());
    }

    @Test
    void createsSimulationEndEvent() {
        var event = new SimulationHistoryEvent(
            3600000L, SIMULATION_ENDED, null, null, 5L
        );

        assertEquals(3600000L, event.timestamp());
        assertEquals(SIMULATION_ENDED, event.type());
        assertNull(event.customerId());
        assertNull(event.employeeId());
        assertEquals(5L, event.sequenceNumber());
    }

    @Test
    void rejectsNegativeTimestamp() {
        assertThrows(IllegalArgumentException.class, () ->
            new SimulationHistoryEvent(
                -1L, CUSTOMER_ARRIVED, 1L, null, 0L
            )
        );
    }

    @Test
    void rejectsNullEventType() {
        assertThrows(IllegalArgumentException.class, () ->
            new SimulationHistoryEvent(
                0L, null, null, null, 0L
            )
        );
    }

    @Test
    void rejectsNegativeSequenceNumber() {
        assertThrows(IllegalArgumentException.class, () ->
            new SimulationHistoryEvent(
                0L, SIMULATION_STARTED, null, null, -1L
            )
        );
    }

    @Test
    void rejectsNonPositiveCustomerIds() {
        for (long id : new long[] {0L, -1L}) {
            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, CUSTOMER_ARRIVED, id, null, 0L
                )
            );
        }
    }

    @Test
    void rejectsNonPositiveEmployeeIds() {
        for (int id : new int[] {0, -1}) {
            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, SERVICE_STARTED, 1L, id, 0L
                )
            );
        }
    }

    @Test
    void rejectsCustomerIdOnSimulationBoundaryEvents() {
        for (var type : new SimulationHistoryEventType[] {
                SIMULATION_STARTED, SIMULATION_ENDED}) {

            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, type, 1L, null, 0L
                )
            );
        }
    }

    @Test
    void rejectsEmployeeIdOnSimulationBoundaryEvents() {
        for (var type : new SimulationHistoryEventType[] {
                SIMULATION_STARTED, SIMULATION_ENDED}) {

            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, type, null, 1, 0L
                )
            );
        }
    }

    @Test
    void rejectsMissingCustomerIdOnCustomerEvents() {
        for (var type : new SimulationHistoryEventType[] {
                CUSTOMER_ARRIVED, CUSTOMER_QUEUED}) {

            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, type, null, null, 0L
                )
            );
        }
    }

    @Test
    void rejectsEmployeeIdOnCustomerEvents() {
        for (var type : new SimulationHistoryEventType[] {
                CUSTOMER_ARRIVED, CUSTOMER_QUEUED}) {

            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, type, 1L, 1, 0L
                )
            );
        }
    }

    @Test
    void rejectsMissingCustomerIdOnServiceEvents() {
        for (var type : new SimulationHistoryEventType[] {
                SERVICE_STARTED, SERVICE_COMPLETED}) {

            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, type, null, 1, 0L
                )
            );
        }
    }

    @Test
    void rejectsMissingEmployeeIdOnServiceEvents() {
        for (var type : new SimulationHistoryEventType[] {
                SERVICE_STARTED, SERVICE_COMPLETED}) {

            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryEvent(
                    0L, type, 1L, null, 0L
                )
            );
        }
    }

    @Test
    void rejectsSimulationStartAfterTimestampZero() {
        assertThrows(IllegalArgumentException.class, () ->
            new SimulationHistoryEvent(
                1L, SIMULATION_STARTED, null, null, 0L
            )
        );
    }

    @Test
    void supportsRecordValueEquality() {
        var first = new SimulationHistoryEvent(
            1000L, SERVICE_STARTED, 1L, 1, 2L
        );

        var second = new SimulationHistoryEvent(
            1000L, SERVICE_STARTED, 1L, 1, 2L
        );

        var different = new SimulationHistoryEvent(
            1000L, SERVICE_STARTED, 1L, 1, 3L
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
