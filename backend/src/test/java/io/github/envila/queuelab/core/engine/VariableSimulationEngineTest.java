package io.github.envila.queuelab.core.engine;

import io.github.envila.queuelab.core.model.SimulationConfig;
import io.github.envila.queuelab.core.model.SimulationMode;
import io.github.envila.queuelab.core.model.SimulationResult;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VariableSimulationEngineTest {

    private SimulationConfig createConfig(
            int employees,
            long seed,
            int variation) {

        return new SimulationConfig(
            employees,
            30,
            180_000L,
            3_600_000L,
            SimulationMode.VARIABLE,
            seed,
            variation
        );
    }

    @Test
    void sameSeedProducesIdenticalResults() {
        SimulationConfig config = createConfig(2, 42L, 30);

        SimulationResult first =
            new SimulationEngine().run(config);

        SimulationResult second =
            new SimulationEngine().run(config);

        assertEquals(first, second);
    }

    @Test
    void differentSeedsProduceDifferentMetrics() {
        SimulationResult first = new SimulationEngine()
            .run(createConfig(2, 42L, 30));

        SimulationResult second = new SimulationEngine()
            .run(createConfig(2, 43L, 30));

        boolean differentMetrics =
            first.totalCustomers() != second.totalCustomers()
            || first.customersServed() != second.customersServed()
            || first.employeeUtilization()
                != second.employeeUtilization();

        assertTrue(differentMetrics);
    }

    @Test
    void repeatedRunsResetRandomState() {
        SimulationEngine engine = new SimulationEngine();

        SimulationConfig config = createConfig(2, 42L, 30);

        SimulationResult first = engine.run(config);

        engine.run(createConfig(5, 99L, 50));

        SimulationResult second = engine.run(config);

        assertEquals(first, second);
    }

    @Test
    void matchesSeed42ReferenceSimulation() {
        SimulationResult result = new SimulationEngine()
            .run(createConfig(2, 42L, 30));

        assertEquals(29, result.totalCustomers());
        assertEquals(28, result.customersServed());

        assertEquals(
            73516.24137931035,
            result.averageWaitingTimeMs(),
            0.000001
        );

        assertEquals(
            291693L,
            result.maximumWaitingTimeMs().longValue()
        );

        assertEquals(
            73.01554166666666,
            result.employeeUtilization(),
            0.000001
        );

        assertEquals(3, result.maximumQueueLength());
        assertEquals(1, result.pendingCustomers());
        assertEquals(28.0, result.throughput(), 0.000001);
    }

    @Test
    void conservesCustomersAcrossMultipleSeeds() {
        for (long seed = 0; seed < 100; seed++) {
            SimulationResult result = new SimulationEngine()
                .run(createConfig(2, seed, 30));

            assertEquals(
                result.totalCustomers(),
                result.customersServed()
                    + result.pendingCustomers()
            );

            assertTrue(result.totalCustomers() >= 1);
            assertTrue(result.pendingCustomers() >= 0);
        }
    }

    @Test
    void metricsRemainWithinValidBounds() {
        for (long seed = 0; seed < 100; seed++) {
            SimulationResult result = new SimulationEngine()
                .run(createConfig(2, seed, 50));

            assertTrue(result.employeeUtilization() >= 0);
            assertTrue(result.employeeUtilization() <= 100);

            assertTrue(result.maximumQueueLength() >= 0);
            assertTrue(result.throughput() >= 0);

            assertTrue(result.averageWaitingTimeMs() >= 0);

            assertTrue(
                result.maximumWaitingTimeMs()
                    >= result.averageWaitingTimeMs()
            );

            assertTrue(
                result.customersServed()
                    <= result.totalCustomers()
            );
        }
    }

    @Test
    void staffingDoesNotChangeArrivalCount() {
        for (long seed = 0; seed < 20; seed++) {
            SimulationResult single = new SimulationEngine()
                .run(createConfig(1, seed, 30));

            SimulationResult multiple = new SimulationEngine()
                .run(createConfig(10, seed, 30));

            assertEquals(
                single.totalCustomers(),
                multiple.totalCustomers()
            );
        }
    }

    @Test
    void supportsVariableArrivalsWithFixedServiceTimes() {
        SimulationConfig config = createConfig(2, 42L, 0);

        SimulationResult result =
            new SimulationEngine().run(config);

        assertEquals(29, result.totalCustomers());

        assertEquals(
            result.totalCustomers(),
            result.customersServed()
                + result.pendingCustomers()
        );

        assertEquals(
            result,
            new SimulationEngine().run(config)
        );
    }

    @Test
    void supportsMinimumSimulationHorizon() {
        SimulationConfig config = new SimulationConfig(
            1,
            30,
            180_000L,
            1L,
            SimulationMode.VARIABLE,
            42L,
            30
        );

        SimulationResult result =
            new SimulationEngine().run(config);

        assertEquals(1, result.totalCustomers());
        assertEquals(0, result.customersServed());
        assertEquals(1, result.pendingCustomers());
        assertEquals(0, result.maximumQueueLength());

        assertEquals(
            100.0,
            result.employeeUtilization(),
            0.000001
        );
    }

    @Test
    void switchingModesDoesNotLeakRandomState() {
        SimulationEngine engine = new SimulationEngine();

        SimulationConfig deterministic =
            new SimulationConfig(
                2, 30, 180_000L, 3_600_000L
            );

        SimulationConfig variable =
            createConfig(2, 42L, 30);

        SimulationResult expected =
            engine.run(deterministic);

        engine.run(variable);

        assertEquals(
            expected,
            engine.run(deterministic)
        );

        assertEquals(
            new SimulationEngine().run(variable),
            engine.run(variable)
        );
    }
}
