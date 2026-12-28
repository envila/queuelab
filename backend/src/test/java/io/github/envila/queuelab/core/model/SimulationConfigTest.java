package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationConfigTest {

    // CFG-001
    @Test
    void shouldAcceptValidConfiguration() {

        SimulationConfig config =
            new SimulationConfig(3, 60, 180_000L, 3_600_000L);

        assertEquals(3, config.employeeCount());
        assertEquals(60, config.arrivalRate());
        assertEquals(180_000L, config.serviceTimeMs());
        assertEquals(3_600_000L, config.simulationDurationMs());
    }

    // CFG-002
    @Test
    void shouldAcceptMinimumValues() {

        SimulationConfig config = assertDoesNotThrow(
            () -> new SimulationConfig(1, 1, 30_000L, 1L)
        );

        assertEquals(1, config.employeeCount());
        assertEquals(1, config.arrivalRate());
        assertEquals(30_000L, config.serviceTimeMs());
        assertEquals(1L, config.simulationDurationMs());
    }

    // CFG-003
    @Test
    void shouldAcceptMaximumValues() {

        SimulationConfig config = assertDoesNotThrow(
            () -> new SimulationConfig(
                20, 300, 1_800_000L, 28_800_000L
            )
        );

        assertEquals(20, config.employeeCount());
        assertEquals(300, config.arrivalRate());
        assertEquals(1_800_000L, config.serviceTimeMs());
        assertEquals(28_800_000L, config.simulationDurationMs());
    }

    // CFG-004
    @Test
    void shouldRejectEmployeeCountBelowMinimum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(0, 60, 180_000L, 3_600_000L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(-1, 60, 180_000L, 3_600_000L)
        );
    }

    // CFG-005
    @Test
    void shouldRejectEmployeeCountAboveMaximum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(21, 60, 180_000L, 3_600_000L)
        );
    }

    // CFG-006
    @Test
    void shouldRejectArrivalRateBelowMinimum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(3, 0, 180_000L, 3_600_000L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(3, -1, 180_000L, 3_600_000L)
        );
    }

    // CFG-007
    @Test
    void shouldRejectArrivalRateAboveMaximum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(3, 301, 180_000L, 3_600_000L)
        );
    }

    // CFG-008
    @Test
    void shouldRejectServiceTimeBelowMinimum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(3, 60, 29_999L, 3_600_000L)
        );
    }

    // CFG-009
    @Test
    void shouldRejectServiceTimeAboveMaximum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(
                3, 60, 1_800_001L, 3_600_000L
            )
        );
    }

    // CFG-010
    @Test
    void shouldRejectNonPositiveSimulationDuration() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(3, 60, 180_000L, 0L)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(3, 60, 180_000L, -1L)
        );
    }

    // CFG-011
    @Test
    void shouldRejectSimulationDurationAboveMaximum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationConfig(
                3, 60, 180_000L, 28_800_001L
            )
        );
    }

    // CFG-012
    @Test
    void shouldConsiderIdenticalConfigurationsEqual() {

        SimulationConfig first =
            new SimulationConfig(3, 60, 180_000L, 3_600_000L);

        SimulationConfig second =
            new SimulationConfig(3, 60, 180_000L, 3_600_000L);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // CFG-013
    @Test
    void shouldConsiderDifferentConfigurationsUnequal() {

        SimulationConfig first =
            new SimulationConfig(3, 60, 180_000L, 3_600_000L);

        SimulationConfig second =
            new SimulationConfig(4, 60, 180_000L, 3_600_000L);

        assertNotEquals(first, second);
    }
}
