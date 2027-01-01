package io.github.mavarazo.lookout.domain.entity;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class SeasonTests {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private static final LocalDate TODAY = LocalDate.ofInstant(NOW, ZoneOffset.UTC);

    static Stream<Arguments> should_only_mark_aired_episodes_as_watched() {
        return Stream.of(arguments(TODAY.plusDays(1), false), arguments(null, false));
    }

    @ParameterizedTest
    @MethodSource
    void should_only_mark_aired_episodes_as_watched(final LocalDate airDate, final boolean expectedWatched) {
        // arrange
        final Season sut = SeasonFixture.create();
        final Episode episode = EpisodeFixture.create();
        episode.setAirDate(airDate);
        sut.addEpisode(episode);

        // act
        sut.markEpisodesAsWatched(true, NOW, TODAY);

        // assert
        assertThat(sut.getEpisodes()).singleElement().returns(expectedWatched, Episode::isWatched);
    }
}
