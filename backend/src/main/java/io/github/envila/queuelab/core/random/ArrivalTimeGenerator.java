package io.github.envila.queuelab.core.random;

import java.util.SplittableRandom;

public final class ArrivalTimeGenerator {

    private static final double MILLIS_PER_HOUR = 3_600_000.0;

    private final double meanIntervalMs;
    private final SplittableRandom random;

    public ArrivalTimeGenerator(int arrivalRate, long seed) {

        if (arrivalRate < 1 || arrivalRate > 300) {
            throw new IllegalArgumentException(
                "Arrival rate must be between 1 and 300 customers per hour."
            );
        }

        this.meanIntervalMs = MILLIS_PER_HOUR / arrivalRate;
        this.random = new SplittableRandom(seed);
    }

    public long nextIntervalMs() {

        double sample = random.nextDouble();

        double intervalMs =
            -meanIntervalMs * Math.log1p(-sample);

        return Math.max(1L, Math.round(intervalMs));
    }
}
