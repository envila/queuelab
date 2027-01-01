package io.github.envila.queuelab.core.random;

import java.util.SplittableRandom;

public final class ServiceTimeGenerator {

    private final long meanServiceTimeMs;
    private final int variationPercent;
    private final SplittableRandom random;

    public ServiceTimeGenerator(
            long meanServiceTimeMs,
            int variationPercent,
            long seed) {

        if (meanServiceTimeMs < 30_000L
                || meanServiceTimeMs > 1_800_000L) {
            throw new IllegalArgumentException(
                "Mean service time must be between 30 seconds and 30 minutes."
            );
        }

        if (variationPercent < 0 || variationPercent > 50) {
            throw new IllegalArgumentException(
                "Service variation must be between 0 and 50 percent."
            );
        }

        this.meanServiceTimeMs = meanServiceTimeMs;
        this.variationPercent = variationPercent;
        this.random = new SplittableRandom(seed);
    }

    public long nextServiceTimeMs() {

        if (variationPercent == 0) {
            return meanServiceTimeMs;
        }

        double variation = variationPercent / 100.0;

        double minimum =
            meanServiceTimeMs * (1.0 - variation);

        double maximum =
            meanServiceTimeMs * (1.0 + variation);

        double durationMs =
            random.nextDouble(minimum, maximum);

        return Math.round(durationMs);
    }
}
