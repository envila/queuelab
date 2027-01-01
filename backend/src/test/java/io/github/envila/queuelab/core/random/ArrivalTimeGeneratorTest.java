package io.github.envila.queuelab.core.random;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ArrivalTimeGeneratorTest {

    @Test
    void rejectsArrivalRateBelowMinimum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ArrivalTimeGenerator(0, 42L)
        );
    }

    @Test
    void rejectsArrivalRateAboveMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ArrivalTimeGenerator(301, 42L)
        );
    }

    @Test
    void acceptsBoundaryArrivalRates() {
        assertDoesNotThrow(
            () -> new ArrivalTimeGenerator(1, 42L)
        );

        assertDoesNotThrow(
            () -> new ArrivalTimeGenerator(300, 42L)
        );
    }

    @Test
    void generatesPositiveIntervals() {
        ArrivalTimeGenerator generator =
            new ArrivalTimeGenerator(300, 42L);

        for (int i = 0; i < 10_000; i++) {
            assertTrue(generator.nextIntervalMs() >= 1L);
        }
    }

    @Test
    void sameSeedProducesIdenticalSequence() {
        ArrivalTimeGenerator first =
            new ArrivalTimeGenerator(30, 42L);

        ArrivalTimeGenerator second =
            new ArrivalTimeGenerator(30, 42L);

        for (int i = 0; i < 1_000; i++) {
            assertEquals(
                first.nextIntervalMs(),
                second.nextIntervalMs()
            );
        }
    }

    @Test
    void differentSeedsProduceDifferentSequences() {
        ArrivalTimeGenerator first =
            new ArrivalTimeGenerator(30, 42L);

        ArrivalTimeGenerator second =
            new ArrivalTimeGenerator(30, 43L);

        boolean differenceFound = false;

        for (int i = 0; i < 100; i++) {
            if (first.nextIntervalMs()
                    != second.nextIntervalMs()) {
                differenceFound = true;
            }
        }

        assertTrue(differenceFound);
    }

    @Test
    void generatesVariableIntervals() {
        ArrivalTimeGenerator generator =
            new ArrivalTimeGenerator(30, 42L);

        Set<Long> intervals = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            intervals.add(generator.nextIntervalMs());
        }

        assertTrue(intervals.size() > 1);
    }

    @Test
    void sampleMeanApproximatesTheoreticalMean() {
        ArrivalTimeGenerator generator =
            new ArrivalTimeGenerator(30, 42L);

        int sampleSize = 100_000;
        long total = 0L;

        for (int i = 0; i < sampleSize; i++) {
            total += generator.nextIntervalMs();
        }

        double expectedMean = 120_000.0;
        double actualMean = (double) total / sampleSize;
        double tolerance = expectedMean * 0.02;

        assertEquals(
            expectedMean,
            actualMean,
            tolerance
        );
    }

    @Test
    void generatorsMaintainIndependentRandomState() {
        ArrivalTimeGenerator first =
            new ArrivalTimeGenerator(30, 42L);

        ArrivalTimeGenerator second =
            new ArrivalTimeGenerator(30, 42L);

        ArrivalTimeGenerator unrelated =
            new ArrivalTimeGenerator(60, 99L);

        for (int i = 0; i < 100; i++) {
            unrelated.nextIntervalMs();

            assertEquals(
                first.nextIntervalMs(),
                second.nextIntervalMs()
            );
        }
    }
}
