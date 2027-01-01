package io.github.envila.queuelab.core.history;

import java.util.ArrayList;
import java.util.List;

/**
 * Records simulation events in chronological order.
 *
 * Each recorder belongs to a single simulation run.
 * This class is not designed for concurrent access.
 */
public final class SimulationHistoryRecorder {

    private final long simulationDurationMs;
    private final List<SimulationHistoryEvent> events;

    private boolean started;
    private boolean finished;

    public SimulationHistoryRecorder(long simulationDurationMs) {

        if (simulationDurationMs <= 0) {
            throw new IllegalArgumentException(
                "Simulation duration must be positive."
            );
        }

        this.simulationDurationMs = simulationDurationMs;
        this.events = new ArrayList<>();
    }

    public void start() {

        if (started) {
            throw new IllegalStateException(
                "History recording has already started."
            );
        }

        append(
            0L,
            SimulationHistoryEventType.SIMULATION_STARTED,
            null,
            null
        );

        started = true;
    }

    public void record(
            long timestamp,
            SimulationHistoryEventType type,
            Long customerId,
            Integer employeeId) {

        ensureRecording();

        if (type == SimulationHistoryEventType.SIMULATION_STARTED
                || type == SimulationHistoryEventType.SIMULATION_ENDED) {
            throw new IllegalArgumentException(
                "Use start() or finish() for simulation boundary events."
            );
        }

        if (timestamp > simulationDurationMs) {
            throw new IllegalArgumentException(
                "History event exceeds the simulation horizon."
            );
        }

        if (timestamp == simulationDurationMs
                && type != SimulationHistoryEventType.SERVICE_COMPLETED) {
            throw new IllegalArgumentException(
                "Only service completions are allowed at the horizon."
            );
        }

        append(timestamp, type, customerId, employeeId);
    }

    public void finish() {

        ensureRecording();

        append(
            simulationDurationMs,
            SimulationHistoryEventType.SIMULATION_ENDED,
            null,
            null
        );

        finished = true;
    }

    private void append(
            long timestamp,
            SimulationHistoryEventType type,
            Long customerId,
            Integer employeeId) {

        SimulationHistoryEvent event =
            new SimulationHistoryEvent(
                timestamp,
                type,
                customerId,
                employeeId,
                events.size()
            );

        if (!events.isEmpty()
                && timestamp < events.getLast().timestamp()) {
            throw new IllegalArgumentException(
                "History events must be recorded chronologically."
            );
        }

        events.add(event);
    }

    private void ensureRecording() {

        if (!started) {
            throw new IllegalStateException(
                "History recording has not started."
            );
        }

        if (finished) {
            throw new IllegalStateException(
                "History recording has already finished."
            );
        }
    }

    public List<SimulationHistoryEvent> getEvents() {
        return List.copyOf(events);
    }

    public int size() {
        return events.size();
    }

    public boolean isFinished() {
        return finished;
    }
}
