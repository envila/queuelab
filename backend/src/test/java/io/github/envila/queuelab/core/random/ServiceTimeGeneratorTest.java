package io.github.envila.queuelab.core.random;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ServiceTimeGeneratorTest {

    @Test
    void rejectsMeanServiceTimeBelowMinimum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceTimeGenerator(29_999L, 30, 42L)
        );
    }

    @Test
    void rejectsMeanServiceTimeAboveMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceTimeGenerator(1_800_001L, 30, 42L)
        );
    }

    @Test
    void rejectsNegativeVariation() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceTimeGenerator(180_000L, -1, 42L)
        );
    }

    @Test
    void rejectsVariationAboveMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceTimeGenerator(180_000L, 51, 42L)
        );
    }

    @Test
    void acceptsBoundaryValues() {
        assertDoesNotThrow(
            () -> new ServiceTimeGenerator(30_000L, 0, 42L)
        );

        assertDoesNotThrow(
            () -> new ServiceTimeGenerator(1_800_000L, 50, 42L)
        );
    }

    @Test
    void zeroVariationProducesConstantServiceTime() {
        ServiceTimeGenerator generator =
            new ServiceTimeGenerator(180_000L, 0, 42L);

        for (int i = 0; i < 1_000; i++) {
            assertEquals(
                180_000L,
                generator.nextServiceTimeMs()
            );
        }
    }

    @Test
    void generatedDurationsRemainWithinAllowedRange() {
        long[] means = {
            30_000L,
            180_000L,
            1_800_000L
        };

        int[] variations = {0, 1, 30, 50};

        for (long mean : means) {
            for (int variation : variations) {
                ServiceTimeGenerator generator =
                    new ServiceTimeGenerator(
                        mean,
                        variation,
                        42L
                    );

                long minimum = Math.round(
                    mean * (1.0 - variation / 100.0)
                );

                long maximum = Math.round(
                    mean * (1.0 + variation / 100.0)
                );

                for (int i = 0; i < 1_000; i++) {
                    long duration =
                        generator.nextServiceTimeMs();

                    assertTrue(duration >= minimum);
                    assertTrue(duration <= maximum);
                    assertTrue(duration > 0L);
                }
            }
        }
    }

    @Test
    void sameSeedProducesIdenticalSequence() {
        ServiceTimeGenerator first =
            new ServiceTimeGenerator(180_000L, 30, 42L);

        ServiceTimeGenerator second =
            new ServiceTimeGenerator(180_000L, 30, 42L);

        for (int i = 0; i < 1_000; i++) {
            assertEquals(
                first.nextServiceTimeMs(),
                second.nextServiceTimeMs()
            );
        }
    }

    @Test
    void differentSeedsProduceDifferentSequences() {
        ServiceTimeGenerator first =
            new ServiceTimeGenerator(180_000L, 30, 42L);

        ServiceTimeGenerator second =
            new ServiceTimeGenerator(180_000L, 30, 43L);

        boolean differenceFound = false;

        for (int i = 0; i < 100; i++) {
            if (first.nextServiceTimeMs()
                    != second.nextServiceTimeMs()) {
                differenceFound = true;
            }
        }

        assertTrue(differenceFound);
    }

    @Test
    void generatesVariableServiceDurations() {
        ServiceTimeGenerator generator =
            new ServiceTimeGenerator(180_000L, 30, 42L);

        Set<Long> durations = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            durations.add(generator.nextServiceTimeMs());
        }

        assertTrue(durations.size() > 1);
    }

    @Test
    void sampleMeanApproximatesConfiguredMean() {
        ServiceTimeGenerator generator =
            new ServiceTimeGenerator(180_000L, 50, 42L);

        int sampleSize = 100_000;
        long total = 0L;

        for (int i = 0; i < sampleSize; i++) {
            total += generator.nextServiceTimeMs();
        }

        double expectedMean = 180_000.0;
        double actualMean = (double) total / sampleSize;
        double tolerance = expectedMean * 0.01;

        assertEquals(
            expectedMean,
            actualMean,
            tolerance
        );
    }

    @Test
    void serviceAndArrivalGeneratorsMaintainIndependentState() {
        ServiceTimeGenerator firstService =
            new ServiceTimeGenerator(180_000L, 30, 42L);

        ServiceTimeGenerator secondService =
            new ServiceTimeGenerator(180_000L, 30, 42L);

        ArrivalTimeGenerator firstArrival =
            new ArrivalTimeGenerator(30, 99L);

        ArrivalTimeGenerator secondArrival =
            new ArrivalTimeGenerator(30, 99L);

        for (int i = 0; i < 1_000; i++) {
            long serviceTime =
                firstService.nextServiceTimeMs();

            long arrivalInterval =
                firstArrival.nextIntervalMs();

            assertEquals(
                arrivalInterval,
                secondArrival.nextIntervalMs()
            );

            assertEquals(
                serviceTime,
                secondService.nextServiceTimeMs()
            );
        }
    }
}
