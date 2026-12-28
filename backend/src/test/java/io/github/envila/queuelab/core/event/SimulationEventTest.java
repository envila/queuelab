package io.github.envila.queuelab.core.event;

import org.junit.jupiter.api.Test;

import java.util.PriorityQueue;

import static org.junit.jupiter.api.Assertions.*;

class SimulationEventTest {

    // EVT-001
    @Test
    void shouldCreateArrivalEvent() {

        SimulationEvent event = new SimulationEvent(
            0L, EventType.CUSTOMER_ARRIVAL, 1L, null, 0L
        );

        assertEquals(0L, event.timestamp());
        assertEquals(EventType.CUSTOMER_ARRIVAL, event.type());
        assertEquals(1L, event.customerId());
        assertNull(event.employeeId());
        assertEquals(0L, event.sequenceNumber());
    }

    // EVT-002
    @Test
    void shouldCreateCompletionEvent() {

        SimulationEvent event = new SimulationEvent(
            180_000L, EventType.SERVICE_COMPLETION, 1L, 1, 1L
        );

        assertEquals(180_000L, event.timestamp());
        assertEquals(EventType.SERVICE_COMPLETION, event.type());
        assertEquals(1L, event.customerId());
        assertEquals(1, event.employeeId());
        assertEquals(1L, event.sequenceNumber());
    }

    // EVT-003
    @Test
    void shouldRejectNegativeTimestamp() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                -1L, EventType.CUSTOMER_ARRIVAL, 1L, null, 0L
            )
        );
    }

    // EVT-004
    @Test
    void shouldRejectNullEventType() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                0L, null, 1L, null, 0L
            )
        );
    }

    // EVT-005
    @Test
    void shouldRejectInvalidCustomerId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                0L, EventType.CUSTOMER_ARRIVAL, 0L, null, 0L
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                0L, EventType.CUSTOMER_ARRIVAL, -1L, null, 0L
            )
        );
    }

    // EVT-006
    @Test
    void shouldRejectNegativeSequenceNumber() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                0L, EventType.CUSTOMER_ARRIVAL, 1L, null, -1L
            )
        );
    }

    // EVT-007
    @Test
    void shouldRejectEmployeeAssignedToArrivalEvent() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                0L, EventType.CUSTOMER_ARRIVAL, 1L, 1, 0L
            )
        );
    }

    // EVT-008
    @Test
    void shouldRejectCompletionWithoutEmployee() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                1000L, EventType.SERVICE_COMPLETION, 1L, null, 0L
            )
        );
    }

    // EVT-009
    @Test
    void shouldRejectInvalidEmployeeId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                1000L, EventType.SERVICE_COMPLETION, 1L, 0, 0L
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEvent(
                1000L, EventType.SERVICE_COMPLETION, 1L, -1, 0L
            )
        );
    }

    // EVT-010
    @Test
    void shouldOrderEventsChronologically() {

        SimulationEvent earlier = new SimulationEvent(
            1000L, EventType.CUSTOMER_ARRIVAL, 1L, null, 1L
        );

        SimulationEvent later = new SimulationEvent(
            2000L, EventType.SERVICE_COMPLETION, 2L, 1, 0L
        );

        assertTrue(
            SimulationEvent.PROCESSING_ORDER.compare(earlier, later) < 0
        );

        assertTrue(
            SimulationEvent.PROCESSING_ORDER.compare(later, earlier) > 0
        );
    }

    // EVT-011
    @Test
    void shouldPrioritizeCompletionOverArrivalAtSameTime() {

        SimulationEvent arrival = new SimulationEvent(
            3000L, EventType.CUSTOMER_ARRIVAL, 2L, null, 1L
        );

        SimulationEvent completion = new SimulationEvent(
            3000L, EventType.SERVICE_COMPLETION, 1L, 1, 2L
        );

        assertTrue(
            SimulationEvent.PROCESSING_ORDER.compare(
                completion, arrival
            ) < 0
        );
    }

    // EVT-012
    @Test
    void shouldUseSequenceNumberToBreakTies() {

        SimulationEvent first = new SimulationEvent(
            3000L, EventType.CUSTOMER_ARRIVAL, 1L, null, 1L
        );

        SimulationEvent second = new SimulationEvent(
            3000L, EventType.CUSTOMER_ARRIVAL, 2L, null, 2L
        );

        assertTrue(
            SimulationEvent.PROCESSING_ORDER.compare(first, second) < 0
        );
    }

    // EVT-013
    @Test
    void shouldProcessPriorityQueueInExpectedOrder() {

        PriorityQueue<SimulationEvent> queue =
            new PriorityQueue<>(SimulationEvent.PROCESSING_ORDER);

        SimulationEvent firstArrival = new SimulationEvent(
            0L, EventType.CUSTOMER_ARRIVAL, 1L, null, 0L
        );

        SimulationEvent secondArrival = new SimulationEvent(
            120_000L, EventType.CUSTOMER_ARRIVAL, 2L, null, 1L
        );

        SimulationEvent firstCompletion = new SimulationEvent(
            180_000L, EventType.SERVICE_COMPLETION, 1L, 1, 2L
        );

        SimulationEvent thirdArrival = new SimulationEvent(
            240_000L, EventType.CUSTOMER_ARRIVAL, 3L, null, 3L
        );

        SimulationEvent fourthArrival = new SimulationEvent(
            360_000L, EventType.CUSTOMER_ARRIVAL, 4L, null, 4L
        );

        SimulationEvent secondCompletion = new SimulationEvent(
            360_000L, EventType.SERVICE_COMPLETION, 2L, 1, 5L
        );

        queue.offer(fourthArrival);
        queue.offer(secondCompletion);
        queue.offer(thirdArrival);
        queue.offer(firstCompletion);
        queue.offer(firstArrival);
        queue.offer(secondArrival);

        assertEquals(6, queue.size());
        assertEquals(firstArrival, queue.peek());
        assertEquals(6, queue.size());

        assertEquals(firstArrival, queue.poll());
        assertEquals(secondArrival, queue.poll());
        assertEquals(firstCompletion, queue.poll());
        assertEquals(thirdArrival, queue.poll());
        assertEquals(secondCompletion, queue.poll());
        assertEquals(fourthArrival, queue.poll());

        assertTrue(queue.isEmpty());
        assertNull(queue.poll());
    }

    // EVT-014
    @Test
    void shouldConsiderIdenticalEventsEqual() {

        SimulationEvent first = new SimulationEvent(
            1000L, EventType.CUSTOMER_ARRIVAL, 1L, null, 0L
        );

        SimulationEvent second = new SimulationEvent(
            1000L, EventType.CUSTOMER_ARRIVAL, 1L, null, 0L
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        assertEquals(
            0,
            SimulationEvent.PROCESSING_ORDER.compare(first, second)
        );
    }
}
