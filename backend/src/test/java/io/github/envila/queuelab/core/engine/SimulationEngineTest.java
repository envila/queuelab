package io.github.envila.queuelab.core.engine;

import io.github.envila.queuelab.core.model.SimulationConfig;
import io.github.envila.queuelab.core.model.SimulationResult;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationEngineTest {

    private static final double DELTA = 0.000001;
    private static final long MINUTE = 60_000L;

    /**
     * QL-001: Reference simulation with a single employee
     * and a growing waiting queue.
     */
    @Test
    void shouldReproduceReferenceScenario() {
        SimulationConfig config = new SimulationConfig(
            1, 30, 3 * MINUTE, 10 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(config, result.configuration()),
            () -> assertEquals(5, result.totalCustomers()),
            () -> assertEquals(3, result.customersServed()),
            () -> assertEquals(
                90_000.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                180_000L, result.maximumWaitingTimeMs()
            ),
            () -> assertEquals(
                100.0, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(2, result.maximumQueueLength()),
            () -> assertEquals(2, result.pendingCustomers()),
            () -> assertEquals(
                18.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-002: Sufficient employee capacity prevents queues.
     */
    @Test
    void shouldAvoidQueuesWhenCapacityIsSufficient() {
        SimulationConfig config = new SimulationConfig(
            2, 30, 2 * MINUTE, 60 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(30, result.totalCustomers()),
            () -> assertEquals(30, result.customersServed()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                0L, result.maximumWaitingTimeMs()
            ),
            () -> assertEquals(
                50.0, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(0, result.maximumQueueLength()),
            () -> assertEquals(0, result.pendingCustomers()),
            () -> assertEquals(
                30.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-003: Balanced arrival and service capacity.
     */
    @Test
    void shouldHandleBalancedCapacityWithoutWaiting() {
        SimulationConfig config = new SimulationConfig(
            4, 60, 4 * MINUTE, 60 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(60, result.totalCustomers()),
            () -> assertEquals(57, result.customersServed()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                0L, result.maximumWaitingTimeMs()
            ),
            () -> assertEquals(
                97.5, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(0, result.maximumQueueLength()),
            () -> assertEquals(3, result.pendingCustomers()),
            () -> assertEquals(
                57.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-004: Service completions at the horizon are included.
     */
    @Test
    void shouldIncludeCompletionExactlyAtHorizon() {
        SimulationConfig config = new SimulationConfig(
            1, 4, 15 * MINUTE, 15 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(1, result.totalCustomers()),
            () -> assertEquals(1, result.customersServed()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                0L, result.maximumWaitingTimeMs()
            ),
            () -> assertEquals(
                100.0, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(0, result.maximumQueueLength()),
            () -> assertEquals(0, result.pendingCustomers()),
            () -> assertEquals(
                4.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-005: Customer arrivals at the horizon are excluded.
     */
    @Test
    void shouldExcludeArrivalExactlyAtHorizon() {
        SimulationConfig config = new SimulationConfig(
            1, 6, MINUTE, 10 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(1, result.totalCustomers()),
            () -> assertEquals(1, result.customersServed()),
            () -> assertEquals(0, result.pendingCustomers()),
            () -> assertEquals(
                10.0, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(
                6.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-007: Unfinished services contribute to utilization
     * but not to the completed customer count.
     */
    @Test
    void shouldIncludePartialBusyTimeForUnfinishedService() {
        SimulationConfig config = new SimulationConfig(
            1, 1, 30 * MINUTE, 15 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(1, result.totalCustomers()),
            () -> assertEquals(0, result.customersServed()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                0L, result.maximumWaitingTimeMs()
            ),
            () -> assertEquals(
                100.0, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(0, result.maximumQueueLength()),
            () -> assertEquals(1, result.pendingCustomers()),
            () -> assertEquals(
                0.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-008: Identical configurations produce identical results.
     */
    @Test
    void shouldProduceDeterministicResults() {
        SimulationConfig config = new SimulationConfig(
            3, 73, 4 * MINUTE, 120 * MINUTE
        );

        SimulationResult first =
            new SimulationEngine().run(config);

        SimulationResult second =
            new SimulationEngine().run(config);

        assertEquals(first, second);
    }

    /**
     * QL-009: Null simulation configurations are rejected.
     */
    @Test
    void shouldRejectNullConfiguration() {
        SimulationEngine engine = new SimulationEngine();

        assertThrows(
            IllegalArgumentException.class,
            () -> engine.run(null)
        );
    }

    /**
     * QL-010: Maximum arrival rate and simulation duration.
     */
    @Test
    void shouldHandleMaximumConfiguration() {
        SimulationConfig config = new SimulationConfig(
            20, 300, 30 * MINUTE, 480 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(2400, result.totalCustomers()),
            () -> assertEquals(301, result.customersServed()),
            () -> assertEquals(2099, result.pendingCustomers()),
            () -> assertEquals(2080, result.maximumQueueLength()),
            () -> assertEquals(
                99.60416666666667,
                result.employeeUtilization(),
                DELTA
            ),
            () -> assertEquals(
                37.625, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-011: Fractional arrival intervals must not
     * accumulate rounding errors.
     */
    @Test
    void shouldAvoidCumulativeArrivalRoundingErrors() {
        SimulationConfig config = new SimulationConfig(
            1, 7, MINUTE, 480 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(56, result.totalCustomers()),
            () -> assertEquals(56, result.customersServed()),
            () -> assertEquals(0, result.pendingCustomers()),
            () -> assertEquals(0, result.maximumQueueLength()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                7.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * QL-012: Sequential runs must reset all mutable state.
     */
    @Test
    void shouldKeepSequentialRunsIndependent() {
        SimulationEngine engine = new SimulationEngine();

        SimulationConfig firstConfig = new SimulationConfig(
            1, 30, 3 * MINUTE, 10 * MINUTE
        );

        SimulationConfig secondConfig = new SimulationConfig(
            5, 120, MINUTE, 60 * MINUTE
        );

        SimulationResult first = engine.run(firstConfig);

        SimulationResult second = engine.run(secondConfig);

        SimulationResult repeated = engine.run(firstConfig);

        SimulationResult independent =
            new SimulationEngine().run(secondConfig);

        assertAll(
            () -> assertEquals(first, repeated),
            () -> assertEquals(second, independent),
            () -> assertNotEquals(first, second),
            () -> assertEquals(5, first.totalCustomers()),
            () -> assertEquals(120, second.totalCustomers())
        );
    }

    /**
     * ENG-011: The minimum internal simulation duration
     * remains valid.
     */
    @Test
    void shouldHandleMinimumSimulationDuration() {
        SimulationConfig config = new SimulationConfig(
            1, 1, 30_000L, 1L
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(1, result.totalCustomers()),
            () -> assertEquals(0, result.customersServed()),
            () -> assertEquals(1, result.pendingCustomers()),
            () -> assertEquals(
                100.0, result.employeeUtilization(), DELTA
            ),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                0.0, result.throughput(), DELTA
            )
        );
    }

    /**
     * ENG-012: Waiting customers must not start service
     * when another service completes at the horizon.
     */
    @Test
    void shouldNotStartNewServiceAtHorizon() {
        SimulationConfig config = new SimulationConfig(
            1, 60, 3 * MINUTE, 3 * MINUTE
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(3, result.totalCustomers()),
            () -> assertEquals(1, result.customersServed()),
            () -> assertEquals(2, result.pendingCustomers()),
            () -> assertEquals(2, result.maximumQueueLength()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            ),
            () -> assertEquals(
                0L, result.maximumWaitingTimeMs()
            ),
            () -> assertEquals(
                100.0, result.employeeUtilization(), DELTA
            )
        );
    }

    /**
     * ENG-013: Core invariants must hold across
     * different simulation configurations.
     */
    @Test
    void shouldPreserveCoreInvariantsAcrossConfigurations() {
        int[] employeeCounts = {1, 5, 20};
        int[] arrivalRates = {1, 30, 73, 300};
        long[] serviceTimes = {
            30_000L, 3 * MINUTE, 30 * MINUTE
        };

        SimulationEngine engine = new SimulationEngine();

        for (int employees : employeeCounts) {
            for (int rate : arrivalRates) {
                for (long service : serviceTimes) {

                    SimulationConfig config =
                        new SimulationConfig(
                            employees,
                            rate,
                            service,
                            60 * MINUTE
                        );

                    SimulationResult result = engine.run(config);

                    assertAll(
                        config.toString(),

                        () -> assertEquals(
                            rate, result.totalCustomers()
                        ),

                        () -> assertTrue(
                            result.customersServed() >= 0
                        ),

                        () -> assertTrue(
                            result.customersServed()
                                <= result.totalCustomers()
                        ),

                        () -> assertEquals(
                            result.totalCustomers()
                                - result.customersServed(),
                            result.pendingCustomers()
                        ),

                        () -> assertTrue(
                            result.employeeUtilization() >= 0
                                && result.employeeUtilization() <= 100
                        ),

                        () -> assertTrue(
                            result.maximumQueueLength() >= 0
                                && result.maximumQueueLength()
                                    <= result.totalCustomers()
                        ),

                        () -> assertTrue(
                            result.averageWaitingTimeMs() >= 0
                        ),

                        () -> assertTrue(
                            result.averageWaitingTimeMs()
                                <= result.maximumWaitingTimeMs()
                        ),

                        () -> assertEquals(
                            (double) result.customersServed(),
                            result.throughput(),
                            DELTA
                        )
                    );
                }
            }
        }
    }

    /**
     * QL-011B: Independently calculated arrival timestamps
     * must preserve the exact simulation boundary.
     */
    @Test
    void shouldPreserveExactArrivalBoundary() {
        SimulationConfig config = new SimulationConfig(
            1, 7, MINUTE, 3_600_001L
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertAll(
            () -> assertEquals(8, result.totalCustomers()),
            () -> assertEquals(7, result.customersServed()),
            () -> assertEquals(1, result.pendingCustomers()),
            () -> assertEquals(0, result.maximumQueueLength()),
            () -> assertEquals(
                0.0, result.averageWaitingTimeMs(), DELTA
            )
        );
    }
}
