package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.entity.SeriesFixture;
import io.github.mavarazo.lookout.tmdb.model.TmdbEpisodeOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

class RefreshSeriesServiceTests extends AbstractIntegrationTests {

    @Autowired
    private RefreshSeriesService sut;

    @Test
    void should_refresh_series_when_new_episode_is_available() {
        // arrange
        final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 1));
        final Season season = series.getSeasons().getFirst();
        final Episode episode = season.getEpisodes().getFirst();

        final TmdbSeriesDto tmdbSeriesDto = TmdbSeriesDto.builder()
                .id(series.getExtId())
                .lastEpisodeToAir(TmdbEpisodeOverviewDto.builder()
                        .id(124)
                        .seasonNumber(season.getSeasonNumber())
                        .episodeNumber(2)
                        .build())
                .seasons(List.of(TmdbSeasonOverviewDto.builder()
                        .id(season.getExtId())
                        .seasonNumber(season.getSeasonNumber())
                        .build()))
                .build();

        final TmdbSeasonDto tmdbSeasonDto = TmdbSeasonDto.builder()
                .id(season.getExtId())
                .seasonNumber(season.getSeasonNumber())
                .episodes(List.of(
                        TmdbEpisodeOverviewDto.builder()
                                .id(episode.getExtId())
                                .seasonNumber(season.getSeasonNumber())
                                .episodeNumber(episode.getEpisodeNumber())
                                .build(),
                        TmdbEpisodeOverviewDto.builder()
                                .id(124)
                                .seasonNumber(season.getSeasonNumber())
                                .episodeNumber(2)
                                .build()))
                .build();

        // act
        sut.refreshSeries(series.getId(), tmdbSeriesDto, List.of(tmdbSeasonDto));

        // assert
        assertThat(testDataManager.findAll(Series.class)).hasSize(1);
        assertThat(testDataManager.findAll(Season.class)).hasSize(1);
        assertThat(testDataManager.findAll(Episode.class))
                .hasSize(2)
                .extracting(Episode::getSeasonNumber, Episode::getEpisodeNumber, Episode::isLast)
                .containsOnly(
                        tuple(season.getSeasonNumber(), episode.getEpisodeNumber(), false),
                        tuple(season.getSeasonNumber(), 2, true));
    }

    @Test
    void should_refresh_series_when_new_season_is_available() {
        // arrange
        final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 1));
        final Season season = series.getSeasons().getFirst();
        final Episode episode = season.getEpisodes().getFirst();

        final TmdbSeriesDto tmdbSeriesDto = TmdbSeriesDto.builder()
                .id(series.getExtId())
                .seasons(List.of(
                        TmdbSeasonOverviewDto.builder()
                                .id(season.getExtId())
                                .seasonNumber(season.getSeasonNumber())
                                .build(),
                        TmdbSeasonOverviewDto.builder().id(124).seasonNumber(2).build()))
                .build();

        final List<TmdbSeasonDto> tmdbSeasonDtos = List.of(
                TmdbSeasonDto.builder()
                        .id(season.getExtId())
                        .seasonNumber(season.getSeasonNumber())
                        .episodes(List.of(TmdbEpisodeOverviewDto.builder()
                                .id(episode.getExtId())
                                .seasonNumber(season.getSeasonNumber())
                                .episodeNumber(episode.getEpisodeNumber())
                                .build()))
                        .build(),
                TmdbSeasonDto.builder()
                        .id(124)
                        .seasonNumber(2)
                        .episodes(List.of(TmdbEpisodeOverviewDto.builder()
                                .id(456)
                                .seasonNumber(2)
                                .episodeNumber(1)
                                .build()))
                        .build());

        // act
        sut.refreshSeries(series.getId(), tmdbSeriesDto, tmdbSeasonDtos);

        // assert
        assertThat(testDataManager.findAll(Series.class)).hasSize(1);
        assertThat(testDataManager.findAll(Season.class))
                .hasSize(2)
                .extracting(Season::getSeasonNumber)
                .containsOnly(1, 2);
        assertThat(testDataManager.findAll(Episode.class))
                .hasSize(2)
                .extracting(Episode::getSeasonNumber, Episode::getEpisodeNumber)
                .containsOnly(tuple(season.getSeasonNumber(), episode.getEpisodeNumber()), tuple(2, 1));
    }

    @Test
    void should_refresh_series_when_metadata_changes() {
        // arrange
        final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 1));
        final Season season = series.getSeasons().getFirst();
        final Episode episode = season.getEpisodes().getFirst();
        episode.setWatchedAt(Instant.now(clock));
        testDataManager.update(episode);

        final TmdbSeriesDto tmdbSeriesDto = TmdbSeriesDto.builder()
                .id(series.getExtId())
                .name("Series 01")
                .overview("Lorem ipsum dolor sit amet")
                .voteAverage(10.0)
                .voteCount(10L)
                .seasons(List.of(TmdbSeasonOverviewDto.builder()
                        .id(season.getExtId())
                        .seasonNumber(season.getSeasonNumber())
                        .build()))
                .build();

        final TmdbSeasonDto tmdbSeasonDto = TmdbSeasonDto.builder()
                .id(season.getExtId())
                .seasonNumber(season.getSeasonNumber())
                .name("Season 01")
                .overview("Lorem ipsum dolor sit amet")
                .voteAverage(10.0)
                .episodes(List.of(TmdbEpisodeOverviewDto.builder()
                        .id(episode.getExtId())
                        .seasonNumber(season.getSeasonNumber())
                        .episodeNumber(episode.getEpisodeNumber())
                        .name("Episode 01")
                        .overview("Lorem ipsum dolor sit amet")
                        .voteAverage(10.0)
                        .voteCount(10L)
                        .build()))
                .build();

        // act
        sut.refreshSeries(series.getId(), tmdbSeriesDto, List.of(tmdbSeasonDto));

        // assert
        assertThat(testDataManager.findAll(Series.class))
                .singleElement()
                .returns("Series 01", Series::getName)
                .returns("Lorem ipsum dolor sit amet", Series::getOverview)
                .returns(10.0, Series::getVoteAverage)
                .returns(10L, Series::getVoteCount);
        assertThat(testDataManager.findAll(Season.class))
                .singleElement()
                .returns("Season 01", Season::getName)
                .returns("Lorem ipsum dolor sit amet", Season::getOverview)
                .returns(10.0, Season::getVoteAverage);
        assertThat(testDataManager.findAll(Episode.class))
                .singleElement()
                .returns("Episode 01", Episode::getName)
                .returns("Lorem ipsum dolor sit amet", Episode::getOverview)
                .returns(10.0, Episode::getVoteAverage)
                .returns(10L, Episode::getVoteCount)
                .returns(true, Episode::isWatched);
    }
}
