package io.github.mavarazo.lookout;

import org.instancio.GeneratorSpecProvider;

import java.time.LocalDate;

public final class FixtureSupport {

    private FixtureSupport() {}

    public static long derivedSeed(final long seed, final long... parts) {
        long hash = seed;
        for (final long part : parts) {
            hash = mix64(hash + 0x9E3779B97F4A7C15L + part);
        }
        return hash;
    }

    private static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public static GeneratorSpecProvider<LocalDate> localDateGeneratorSpec() {
        return gen -> gen.temporal().localDate().range(LocalDate.of(2000, 1, 1), LocalDate.of(2025, 12, 31));
    }
}
