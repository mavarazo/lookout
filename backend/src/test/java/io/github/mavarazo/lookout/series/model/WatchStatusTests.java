package io.github.mavarazo.lookout.series.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class WatchStatusTests {

    private static final Instant DROPPED_AT = Instant.parse("2024-01-01T00:00:00Z");

    @Test
    void should_be_dropped_regardless_of_progress() {
        assertThat(WatchStatus.of(DROPPED_AT, 5, 5, false)).isEqualTo(WatchStatus.DROPPED);
        assertThat(WatchStatus.of(DROPPED_AT, 0, 0, true)).isEqualTo(WatchStatus.DROPPED);
    }

    @Test
    void should_be_planned_when_nothing_aired_or_nothing_watched() {
        assertThat(WatchStatus.of(null, 0, 0, true)).isEqualTo(WatchStatus.PLANNED);
        assertThat(WatchStatus.of(null, 0, 4, false)).isEqualTo(WatchStatus.PLANNED);
    }

    @Test
    void should_be_watching_when_partially_watched_even_if_not_in_production() {
        assertThat(WatchStatus.of(null, 2, 5, false)).isEqualTo(WatchStatus.WATCHING);
    }

    @Test
    void should_be_watching_when_caught_up_and_in_production() {
        assertThat(WatchStatus.of(null, 5, 5, true)).isEqualTo(WatchStatus.WATCHING);
    }

    @Test
    void should_be_completed_when_caught_up_and_not_in_production() {
        assertThat(WatchStatus.of(null, 5, 5, false)).isEqualTo(WatchStatus.COMPLETED);
    }
}
