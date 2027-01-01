package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VariableSimulationConfigTest {

    private SimulationConfig createConfig(
            SimulationMode mode,
            long seed,
            int variation) {

        return new SimulationConfig(
            2,
            30,
            180_000L,
            3_600_000L,
            mode,
            seed,
            variation
        );
    }

    @Test
    void legacyConstructorUsesDeterministicDefaults() {
        SimulationConfig config = new SimulationConfig(
            2, 30, 180_000L, 3_600_000L
        );

        assertEquals(
            SimulationMode.DETERMINISTIC,
            config.simulationMode()
        );

        assertEquals(0L, config.seed());
        assertEquals(0, config.serviceVariationPercent());
    }

    @Test
    void acceptsValidVariableConfiguration() {
        SimulationConfig config = createConfig(
            SimulationMode.VARIABLE, 42L, 30
        );

        assertEquals(
            SimulationMode.VARIABLE,
            config.simulationMode()
        );

        assertEquals(42L, config.seed());
        assertEquals(30, config.serviceVariationPercent());
        assertEquals(2, config.employeeCount());
        assertEquals(30, config.arrivalRate());
        assertEquals(180_000L, config.serviceTimeMs());
        assertEquals(3_600_000L, config.simulationDurationMs());
    }

    @Test
    void rejectsNullSimulationMode() {
        assertThrows(
            IllegalArgumentException.class,
            () -> createConfig(null, 42L, 0)
        );
    }

    @Test
    void rejectsNegativeServiceVariation() {
        assertThrows(
            IllegalArgumentException.class,
            () -> createConfig(
                SimulationMode.VARIABLE, 42L, -1
            )
        );
    }

    @Test
    void rejectsServiceVariationAboveMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> createConfig(
                SimulationMode.VARIABLE, 42L, 51
            )
        );
    }

    @Test
    void deterministicModeRejectsServiceVariation() {
        assertThrows(
            IllegalArgumentException.class,
            () -> createConfig(
                SimulationMode.DETERMINISTIC, 0L, 30
            )
        );
    }

    @Test
    void variableModeAcceptsZeroServiceVariation() {
        assertDoesNotThrow(
            () -> createConfig(
                SimulationMode.VARIABLE, 42L, 0
            )
        );
    }

    @Test
    void variableModeAcceptsMaximumServiceVariation() {
        assertDoesNotThrow(
            () -> createConfig(
                SimulationMode.VARIABLE, 42L, 50
            )
        );
    }

    @Test
    void acceptsFullLongSeedRange() {
        long[] seeds = {
            Long.MIN_VALUE,
            -1L,
            0L,
            1L,
            Long.MAX_VALUE
        };

        for (long seed : seeds) {
            SimulationConfig config = createConfig(
                SimulationMode.VARIABLE, seed, 30
            );

            assertEquals(seed, config.seed());
        }
    }

    @Test
    void equivalentConfigurationsAreEqual() {
        SimulationConfig legacy = new SimulationConfig(
            2, 30, 180_000L, 3_600_000L
        );

        SimulationConfig explicit = createConfig(
            SimulationMode.DETERMINISTIC, 0L, 0
        );

        assertEquals(legacy, explicit);
        assertEquals(legacy.hashCode(), explicit.hashCode());

        SimulationConfig variable = createConfig(
            SimulationMode.VARIABLE, 42L, 30
        );

        assertNotEquals(legacy, variable);
    }
}
