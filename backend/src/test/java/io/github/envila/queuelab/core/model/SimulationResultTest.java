package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationResultTest {

    private static final SimulationConfig CONFIG =
        new SimulationConfig(1, 30, 180_000L, 600_000L);

    private static final double DELTA = 0.000001;

    private SimulationResult createReferenceResult() {
        return new SimulationResult(
            CONFIG,
            5,
            3,
            90_000.0,
            180_000L,
            100.0,
            2,
            2,
            18.0
        );
    }

    // RES-001
    @Test
    void shouldCreateValidSimulationResult() {
        SimulationResult result = createReferenceResult();

        assertEquals(CONFIG, result.configuration());
        assertEquals(5, result.totalCustomers());
        assertEquals(3, result.customersServed());
        assertEquals(
            90_000.0, result.averageWaitingTimeMs(), DELTA
        );
        assertEquals(
            Long.valueOf(180_000L),
            result.maximumWaitingTimeMs()
        );
        assertEquals(
            100.0, result.employeeUtilization(), DELTA
        );
        assertEquals(2, result.maximumQueueLength());
        assertEquals(2, result.pendingCustomers());
        assertEquals(18.0, result.throughput(), DELTA);
    }

    // RES-002
    @Test
    void shouldConsiderIdenticalResultsEqual() {
        SimulationResult first = createReferenceResult();
        SimulationResult second = createReferenceResult();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotSame(first, second);
    }

    // RES-003
    @Test
    void shouldConsiderDifferentResultsUnequal() {
        SimulationResult first = createReferenceResult();

        SimulationResult second = new SimulationResult(
            CONFIG, 5, 3, 90_000.0, 180_000L,
            100.0, 3, 2, 18.0
        );

        assertNotEquals(first, second);
    }

    // RES-004
    @Test
    void shouldRejectNullConfiguration() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                null, 5, 3, 90_000.0, 180_000L,
                100.0, 2, 2, 18.0
            )
        );
    }

    // RES-005
    @Test
    void shouldRejectNegativeCustomerCounters() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, -1, 0, null, null,
                0.0, 0, -1, 0.0
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, -1, null, null,
                0.0, 0, 6, 0.0
            )
        );
    }

    // RES-006
    @Test
    void shouldRejectCompletionsExceedingArrivals() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 6, 0.0, 0L,
                100.0, 0, -1, 36.0
            )
        );
    }

    // RES-007
    @Test
    void shouldRejectInconsistentPendingCustomers() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, 180_000L,
                100.0, 2, 4, 18.0
            )
        );
    }

    // RES-008
    @Test
    void shouldAcceptUnknownWaitingTimes() {
        SimulationResult result = new SimulationResult(
            CONFIG, 0, 0, null, null,
            0.0, 0, 0, 0.0
        );

        assertNull(result.averageWaitingTimeMs());
        assertNull(result.maximumWaitingTimeMs());
        assertEquals(0, result.customersServed());
    }

    // RES-009
    @Test
    void shouldRejectPartiallyUnknownWaitingTimes() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, null, 180_000L,
                100.0, 2, 2, 18.0
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, null,
                100.0, 2, 2, 18.0
            )
        );
    }

    // RES-010
    @Test
    void shouldRejectNegativeWaitingTimes() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, -1.0, 180_000L,
                100.0, 2, 2, 18.0
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 0.0, -1L,
                100.0, 2, 2, 18.0
            )
        );
    }

    // RES-011
    @Test
    void shouldRejectAverageWaitingTimeExceedingMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 200_000.0, 180_000L,
                100.0, 2, 2, 18.0
            )
        );
    }

    // RES-012
    @Test
    void shouldRejectCompletionsWithoutWaitingTimeMetrics() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, null, null,
                100.0, 2, 2, 18.0
            )
        );
    }

    // RES-013
    @Test
    void shouldValidateUtilizationBoundaries() {
        SimulationResult idle = new SimulationResult(
            CONFIG, 0, 0, null, null,
            0.0, 0, 0, 0.0
        );

        assertEquals(
            0.0, idle.employeeUtilization(), DELTA
        );

        assertEquals(
            100.0,
            createReferenceResult().employeeUtilization(),
            DELTA
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, 180_000L,
                -0.1, 2, 2, 18.0
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, 180_000L,
                100.1, 2, 2, 18.0
            )
        );
    }

    // RES-014
    @Test
    void shouldRejectInvalidMaximumQueueLength() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, 180_000L,
                100.0, -1, 2, 18.0
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, 180_000L,
                100.0, 6, 2, 18.0
            )
        );
    }

    // RES-015
    @Test
    void shouldRejectNegativeThroughput() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationResult(
                CONFIG, 5, 3, 90_000.0, 180_000L,
                100.0, 2, 2, -1.0
            )
        );
    }

    // RES-016
    @Test
    void shouldRejectNonFiniteMetricValues() {
        double[] invalidValues = {
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        };

        for (double invalid : invalidValues) {
            assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationResult(
                    CONFIG, 5, 3, invalid, 180_000L,
                    100.0, 2, 2, 18.0
                )
            );

            assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationResult(
                    CONFIG, 5, 3, 90_000.0, 180_000L,
                    invalid, 2, 2, 18.0
                )
            );

            assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationResult(
                    CONFIG, 5, 3, 90_000.0, 180_000L,
                    100.0, 2, 2, invalid
                )
            );
        }
    }

    // RES-017
    @Test
    void shouldAcceptWaitingTimesWithoutCompletedServices() {
        SimulationConfig shortConfig =
            new SimulationConfig(1, 1, 180_000L, 60_000L);

        SimulationResult result = new SimulationResult(
            shortConfig, 1, 0, 0.0, 0L,
            100.0, 0, 1, 0.0
        );

        assertEquals(0, result.customersServed());
        assertEquals(1, result.pendingCustomers());
        assertEquals(
            0.0, result.averageWaitingTimeMs(), DELTA
        );
        assertEquals(
            Long.valueOf(0L),
            result.maximumWaitingTimeMs()
        );
        assertEquals(0.0, result.throughput(), DELTA);
    }
}
