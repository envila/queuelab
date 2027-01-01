package io.github.envila.queuelab.core.history;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static io.github.envila.queuelab.core.history.SimulationHistoryEventType.*;

class SimulationHistoryRecorderTest {

    private static final long DURATION = 600000L;

    private SimulationHistoryRecorder startedRecorder() {
        var recorder = new SimulationHistoryRecorder(DURATION);
        recorder.start();
        return recorder;
    }

    @Test
    void rejectsNonPositiveDuration() {
        for (long duration : new long[] {0L, -1L}) {
            assertThrows(IllegalArgumentException.class, () ->
                new SimulationHistoryRecorder(duration)
            );
        }
    }

    @Test
    void startsWithEmptyHistory() {
        var recorder = new SimulationHistoryRecorder(DURATION);

        assertEquals(0, recorder.size());
        assertTrue(recorder.getEvents().isEmpty());
        assertFalse(recorder.isFinished());
    }

    @Test
    void recordsSimulationStart() {
        var recorder = startedRecorder();

        assertEquals(1, recorder.size());
        assertEquals(
            new SimulationHistoryEvent(
                0L, SIMULATION_STARTED, null, null, 0L
            ),
            recorder.getEvents().getFirst()
        );
        assertFalse(recorder.isFinished());
    }

    @Test
    void rejectsDuplicateStart() {
        var recorder = startedRecorder();

        assertThrows(IllegalStateException.class, recorder::start);
        assertEquals(1, recorder.size());
    }

    @Test
    void rejectsRecordingBeforeStart() {
        var recorder = new SimulationHistoryRecorder(DURATION);

        assertThrows(IllegalStateException.class, () ->
            recorder.record(0L, CUSTOMER_ARRIVED, 1L, null)
        );
        assertEquals(0, recorder.size());
    }

    @Test
    void rejectsFinishBeforeStart() {
        var recorder = new SimulationHistoryRecorder(DURATION);

        assertThrows(IllegalStateException.class, recorder::finish);
        assertFalse(recorder.isFinished());
    }

    @Test
    void recordsCustomerArrival() {
        var recorder = startedRecorder();

        recorder.record(1000L, CUSTOMER_ARRIVED, 1L, null);

        assertEquals(
            new SimulationHistoryEvent(
                1000L, CUSTOMER_ARRIVED, 1L, null, 1L
            ),
            recorder.getEvents().getLast()
        );
    }

    @Test
    void recordsCustomerQueued() {
        var recorder = startedRecorder();

        recorder.record(1000L, CUSTOMER_ARRIVED, 1L, null);
        recorder.record(1000L, CUSTOMER_QUEUED, 1L, null);

        assertEquals(
            new SimulationHistoryEvent(
                1000L, CUSTOMER_QUEUED, 1L, null, 2L
            ),
            recorder.getEvents().getLast()
        );
    }

    @Test
    void recordsServiceStart() {
        var recorder = startedRecorder();

        recorder.record(0L, CUSTOMER_ARRIVED, 1L, null);
        recorder.record(0L, SERVICE_STARTED, 1L, 1);

        assertEquals(
            new SimulationHistoryEvent(
                0L, SERVICE_STARTED, 1L, 1, 2L
            ),
            recorder.getEvents().getLast()
        );
    }

    @Test
    void recordsServiceCompletion() {
        var recorder = startedRecorder();

        recorder.record(0L, CUSTOMER_ARRIVED, 1L, null);
        recorder.record(0L, SERVICE_STARTED, 1L, 1);
        recorder.record(180000L, SERVICE_COMPLETED, 1L, 1);

        assertEquals(
            new SimulationHistoryEvent(
                180000L, SERVICE_COMPLETED, 1L, 1, 3L
            ),
            recorder.getEvents().getLast()
        );
    }

    @Test
    void assignsConsecutiveSequenceNumbers() {
        var recorder = startedRecorder();

        recorder.record(0L, CUSTOMER_ARRIVED, 1L, null);
        recorder.record(0L, SERVICE_STARTED, 1L, 1);
        recorder.record(180000L, SERVICE_COMPLETED, 1L, 1);
        recorder.finish();

        var events = recorder.getEvents();

        assertEquals(5, events.size());

        for (int i = 0; i < events.size(); i++) {
            assertEquals((long) i, events.get(i).sequenceNumber());
        }
    }

    @Test
    void preservesOrderOfEventsWithSameTimestamp() {
        var recorder = startedRecorder();

        recorder.record(0L, CUSTOMER_ARRIVED, 1L, null);
        recorder.record(0L, SERVICE_STARTED, 1L, 1);
        recorder.record(0L, CUSTOMER_ARRIVED, 2L, null);
        recorder.record(0L, CUSTOMER_QUEUED, 2L, null);

        var events = recorder.getEvents();

        assertEquals(SIMULATION_STARTED, events.get(0).type());
        assertEquals(CUSTOMER_ARRIVED, events.get(1).type());
        assertEquals(SERVICE_STARTED, events.get(2).type());
        assertEquals(CUSTOMER_ARRIVED, events.get(3).type());
        assertEquals(CUSTOMER_QUEUED, events.get(4).type());
    }

    @Test
    void rejectsEventsBeforeLastTimestamp() {
        var recorder = startedRecorder();

        recorder.record(2000L, CUSTOMER_ARRIVED, 1L, null);

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(1000L, CUSTOMER_ARRIVED, 2L, null)
        );

        assertEquals(2, recorder.size());
    }

    @Test
    void rejectsEventsBeyondSimulationHorizon() {
        var recorder = startedRecorder();

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(
                DURATION + 1L, CUSTOMER_ARRIVED, 1L, null
            )
        );

        assertEquals(1, recorder.size());
    }

    @Test
    void allowsServiceCompletionAtSimulationHorizon() {
        var recorder = startedRecorder();

        recorder.record(420000L, CUSTOMER_ARRIVED, 1L, null);
        recorder.record(420000L, SERVICE_STARTED, 1L, 1);
        recorder.record(DURATION, SERVICE_COMPLETED, 1L, 1);
        recorder.finish();

        var events = recorder.getEvents();

        assertEquals(SERVICE_COMPLETED, events.get(3).type());
        assertEquals(SIMULATION_ENDED, events.get(4).type());
        assertEquals(DURATION, events.get(3).timestamp());
        assertEquals(DURATION, events.get(4).timestamp());
    }

    @Test
    void rejectsNonCompletionEventsAtSimulationHorizon() {
        var recorder = startedRecorder();

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(DURATION, CUSTOMER_ARRIVED, 1L, null)
        );

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(DURATION, CUSTOMER_QUEUED, 1L, null)
        );

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(DURATION, SERVICE_STARTED, 1L, 1)
        );

        assertEquals(1, recorder.size());
    }

    @Test
    void rejectsManualSimulationStartEvent() {
        var recorder = startedRecorder();

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(0L, SIMULATION_STARTED, null, null)
        );

        assertEquals(1, recorder.size());
    }

    @Test
    void rejectsManualSimulationEndEvent() {
        var recorder = startedRecorder();

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(
                DURATION, SIMULATION_ENDED, null, null
            )
        );

        assertFalse(recorder.isFinished());
    }

    @Test
    void finishesAtConfiguredHorizon() {
        var recorder = startedRecorder();

        recorder.finish();

        assertTrue(recorder.isFinished());
        assertEquals(2, recorder.size());

        assertEquals(
            new SimulationHistoryEvent(
                DURATION, SIMULATION_ENDED, null, null, 1L
            ),
            recorder.getEvents().getLast()
        );
    }

    @Test
    void rejectsDuplicateFinish() {
        var recorder = startedRecorder();
        recorder.finish();

        assertThrows(IllegalStateException.class, recorder::finish);
        assertEquals(2, recorder.size());
    }

    @Test
    void rejectsRecordingAfterFinish() {
        var recorder = startedRecorder();
        recorder.finish();

        assertThrows(IllegalStateException.class, () ->
            recorder.record(1000L, CUSTOMER_ARRIVED, 1L, null)
        );

        assertEquals(2, recorder.size());
    }

    @Test
    void returnsImmutableEventList() {
        var recorder = startedRecorder();
        var events = recorder.getEvents();

        assertThrows(UnsupportedOperationException.class, () ->
            events.add(events.getFirst())
        );

        assertThrows(UnsupportedOperationException.class, () ->
            events.remove(0)
        );

        assertThrows(UnsupportedOperationException.class, () ->
            events.set(0, events.getFirst())
        );

        assertEquals(1, recorder.size());
    }

    @Test
    void returnsIndependentHistorySnapshots() {
        var recorder = startedRecorder();
        var firstSnapshot = recorder.getEvents();

        recorder.record(1000L, CUSTOMER_ARRIVED, 1L, null);

        var secondSnapshot = recorder.getEvents();

        recorder.finish();

        assertEquals(1, firstSnapshot.size());
        assertEquals(2, secondSnapshot.size());
        assertEquals(3, recorder.size());
    }

    @Test
    void invalidEventsDoNotConsumeSequenceNumbers() {
        var recorder = startedRecorder();

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(-1L, CUSTOMER_ARRIVED, 1L, null)
        );

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(0L, null, null, null)
        );

        assertThrows(IllegalArgumentException.class, () ->
            recorder.record(0L, SERVICE_STARTED, 1L, null)
        );

        assertEquals(1, recorder.size());

        recorder.record(1000L, CUSTOMER_ARRIVED, 1L, null);

        assertEquals(2, recorder.size());
        assertEquals(
            1L,
            recorder.getEvents().getLast().sequenceNumber()
        );

        recorder.finish();

        assertTrue(recorder.isFinished());
        assertEquals(
            2L,
            recorder.getEvents().getLast().sequenceNumber()
        );
    }
}
