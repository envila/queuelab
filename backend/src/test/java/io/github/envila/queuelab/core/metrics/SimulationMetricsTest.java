package io.github.envila.queuelab.core.metrics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationMetricsTest {

    private static final double DELTA = 0.000001;

    // MET-001
    @Test
    void shouldStartWithEmptyMetrics() {
        SimulationMetrics metrics = new SimulationMetrics();

        assertEquals(0, metrics.getTotalCustomers());
        assertEquals(0, metrics.getCustomersServed());
        assertEquals(0, metrics.getCustomersStartedService());
        assertEquals(0, metrics.getMaximumQueueLength());
        assertEquals(0, metrics.getPendingCustomers());
        assertNull(metrics.getAverageWaitingTime());
        assertNull(metrics.getMaximumWaitingTime());
    }

    // MET-002
    @Test
    void shouldRecordCustomerArrivals() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordArrival();
        metrics.recordArrival();

        assertEquals(3, metrics.getTotalCustomers());
    }

    // MET-003
    @Test
    void shouldRecordStartedServices() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordArrival();

        metrics.recordServiceStart(0L);
        metrics.recordServiceStart(1000L);

        assertEquals(2, metrics.getCustomersStartedService());
        assertEquals(0, metrics.getCustomersServed());
    }

    // MET-004
    @Test
    void shouldRecordCompletedServices() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordServiceStart(0L);
        metrics.recordServiceCompletion();

        assertEquals(1, metrics.getCustomersServed());
        assertEquals(1, metrics.getCustomersStartedService());
    }

    // MET-005
    @Test
    void shouldCalculateAverageWaitingTime() {
        SimulationMetrics metrics = new SimulationMetrics();

        for (int i = 0; i < 3; i++) {
            metrics.recordArrival();
        }

        metrics.recordServiceStart(0L);
        metrics.recordServiceStart(3000L);
        metrics.recordServiceStart(6000L);

        assertEquals(
            3000.0, metrics.getAverageWaitingTime(), DELTA
        );
    }

    // MET-006
    @Test
    void shouldTrackMaximumWaitingTime() {
        SimulationMetrics metrics = new SimulationMetrics();

        for (int i = 0; i < 3; i++) {
            metrics.recordArrival();
        }

        metrics.recordServiceStart(2000L);
        metrics.recordServiceStart(8000L);
        metrics.recordServiceStart(3000L);

        assertEquals(
            Long.valueOf(8000L),
            metrics.getMaximumWaitingTime()
        );
    }

    // MET-007
    @Test
    void shouldPreserveDecimalWaitingTimePrecision() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordArrival();

        metrics.recordServiceStart(1L);
        metrics.recordServiceStart(2L);

        assertEquals(
            1.5, metrics.getAverageWaitingTime(), DELTA
        );
    }

    // MET-008
    @Test
    void shouldReturnNullWhenNoServiceHasStarted() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();

        assertNull(metrics.getAverageWaitingTime());
        assertNull(metrics.getMaximumWaitingTime());
    }

    // MET-009
    @Test
    void shouldReturnZeroForImmediateService() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordServiceStart(0L);

        assertEquals(
            0.0, metrics.getAverageWaitingTime(), DELTA
        );

        assertEquals(
            Long.valueOf(0L),
            metrics.getMaximumWaitingTime()
        );
    }

    // MET-010
    @Test
    void shouldTrackMaximumQueueLength() {
        SimulationMetrics metrics = new SimulationMetrics();

        for (int i = 0; i < 5; i++) {
            metrics.recordArrival();
        }

        metrics.recordQueueLength(0);
        metrics.recordQueueLength(2);
        metrics.recordQueueLength(5);
        metrics.recordQueueLength(3);
        metrics.recordQueueLength(0);

        assertEquals(5, metrics.getMaximumQueueLength());
    }

    // MET-011
    @Test
    void shouldCalculatePendingCustomers() {
        SimulationMetrics metrics = new SimulationMetrics();

        for (int i = 0; i < 5; i++) {
            metrics.recordArrival();
        }

        metrics.recordServiceStart(0L);
        metrics.recordServiceCompletion();

        metrics.recordServiceStart(1000L);
        metrics.recordServiceCompletion();

        metrics.recordServiceStart(2000L);

        assertEquals(5, metrics.getTotalCustomers());
        assertEquals(3, metrics.getCustomersStartedService());
        assertEquals(2, metrics.getCustomersServed());
        assertEquals(3, metrics.getPendingCustomers());
    }

    // MET-012
    @Test
    void shouldCalculateEmployeeUtilization() {
        SimulationMetrics metrics = new SimulationMetrics();

        assertEquals(
            75.0,
            metrics.calculateUtilization(9000L, 12000L),
            DELTA
        );

        assertEquals(
            100.0 / 3.0,
            metrics.calculateUtilization(1L, 3L),
            DELTA
        );
    }

    // MET-013
    @Test
    void shouldSupportUtilizationBoundaryValues() {
        SimulationMetrics metrics = new SimulationMetrics();

        assertEquals(
            0.0,
            metrics.calculateUtilization(0L, 10000L),
            DELTA
        );

        assertEquals(
            100.0,
            metrics.calculateUtilization(10000L, 10000L),
            DELTA
        );
    }

    // MET-014
    @Test
    void shouldCalculateThroughput() {
        SimulationMetrics metrics = new SimulationMetrics();

        for (int i = 0; i < 40; i++) {
            metrics.recordArrival();
            metrics.recordServiceStart(0L);
            metrics.recordServiceCompletion();
        }

        assertEquals(
            80.0,
            metrics.calculateThroughput(1800000L),
            DELTA
        );

        assertEquals(
            40.0,
            metrics.calculateThroughput(3600000L),
            DELTA
        );

        assertEquals(
            40.0 / 3.0,
            metrics.calculateThroughput(10800000L),
            DELTA
        );
    }

    // MET-015
    @Test
    void shouldReturnZeroThroughputWithoutCompletions() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordServiceStart(0L);

        assertEquals(
            0.0,
            metrics.calculateThroughput(3600000L),
            DELTA
        );
    }

    // MET-016
    @Test
    void shouldRejectNegativeWaitingTime() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.recordServiceStart(-1L)
        );

        assertEquals(0, metrics.getCustomersStartedService());
        assertNull(metrics.getAverageWaitingTime());
        assertNull(metrics.getMaximumWaitingTime());
    }

    // MET-017
    @Test
    void shouldRejectStartedServicesExceedingArrivals() {
        SimulationMetrics metrics = new SimulationMetrics();

        assertThrows(
            IllegalStateException.class,
            () -> metrics.recordServiceStart(0L)
        );

        metrics.recordArrival();
        metrics.recordServiceStart(1000L);

        assertThrows(
            IllegalStateException.class,
            () -> metrics.recordServiceStart(5000L)
        );

        assertEquals(1, metrics.getCustomersStartedService());

        assertEquals(
            1000.0, metrics.getAverageWaitingTime(), DELTA
        );

        assertEquals(
            Long.valueOf(1000L),
            metrics.getMaximumWaitingTime()
        );
    }

    // MET-018
    @Test
    void shouldRejectCompletedServicesExceedingStarts() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();

        assertThrows(
            IllegalStateException.class,
            metrics::recordServiceCompletion
        );

        metrics.recordServiceStart(0L);
        metrics.recordServiceCompletion();

        assertThrows(
            IllegalStateException.class,
            metrics::recordServiceCompletion
        );

        assertEquals(1, metrics.getCustomersServed());
        assertEquals(0, metrics.getPendingCustomers());
    }

    // MET-019
    @Test
    void shouldRejectNegativeQueueLength() {
        SimulationMetrics metrics = new SimulationMetrics();

        metrics.recordArrival();
        metrics.recordQueueLength(1);

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.recordQueueLength(-1)
        );

        assertEquals(1, metrics.getMaximumQueueLength());
    }

    // MET-020
    @Test
    void shouldRejectInvalidCalculationParameters() {
        SimulationMetrics metrics = new SimulationMetrics();

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.calculateUtilization(0L, 0L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.calculateUtilization(0L, -1L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.calculateUtilization(-1L, 1000L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.calculateUtilization(1001L, 1000L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.calculateThroughput(0L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> metrics.calculateThroughput(-1L)
        );
    }
}
