package io.github.mavarazo.lookout.dashboard;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.api.DashboardApi;
import io.github.mavarazo.lookout.api.model.ContinueWatchingDto;
import io.github.mavarazo.lookout.api.model.DashboardDto;
import io.github.mavarazo.lookout.api.model.RecentlyAddedDto;
import io.github.mavarazo.lookout.api.model.StatsDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.entity.SeriesFixture;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.get;
import static org.assertj.core.api.Assertions.assertThat;

class DashboardApiIntegrationTests extends AbstractIntegrationTests {

    @Nested
    class GetDashboardTests {

        @Test
        void should_return_status_200_and_dashboard() {
            // arrange
            final Series series = SeriesFixture.createWithSeasons(1515L, 2, 3);
            setAirDates(series, LocalDate.of(2024, 1, 1));
            firstEpisode(series).markAsWatched(Instant.parse("2024-01-10T20:00:00Z"));
            testDataManager.save(series);

            // act && assert
            final DashboardDto result = get(DashboardApi.PATH_GET_DASHBOARD)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }

        @Test
        void should_return_status_200_and_empty_dashboard() {
            // act && assert
            final DashboardDto result = get(DashboardApi.PATH_GET_DASHBOARD)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }

        @Test
        void should_only_include_partially_watched_series_with_aired_next_episode() {
            // arrange
            final Series olderWatched = SeriesFixture.createWithSeasons(1515L, 1, 3);
            setAirDates(olderWatched, LocalDate.of(2024, 1, 1));
            firstEpisode(olderWatched).markAsWatched(Instant.parse("2024-05-01T20:00:00Z"));

            final Series newerWatched = SeriesFixture.createWithSeasons(2020L, 1, 2);
            setAirDates(newerWatched, LocalDate.of(2024, 1, 1));
            firstEpisode(newerWatched).markAsWatched(Instant.parse("2024-06-01T20:00:00Z"));

            final Series fullyWatched = SeriesFixture.createWithSeasons(3030L, 1, 1);
            setAirDates(fullyWatched, LocalDate.of(2024, 1, 1));
            firstEpisode(fullyWatched).markAsWatched(Instant.parse("2024-07-01T20:00:00Z"));

            final Series futureNextEpisode = SeriesFixture.createWithSeasons(4040L, 1, 2);
            setAirDates(futureNextEpisode, LocalDate.of(2024, 1, 1));
            futureNextEpisode
                    .getSeasons()
                    .getFirst()
                    .getEpisodes()
                    .getLast()
                    .setAirDate(LocalDate.now(clock).plusDays(30));
            firstEpisode(futureNextEpisode).markAsWatched(Instant.parse("2024-08-01T20:00:00Z"));

            final Series unwatched = SeriesFixture.createWithSeasons(5050L, 1, 1);
            setAirDates(unwatched, LocalDate.of(2024, 1, 1));

            List.of(olderWatched, newerWatched, fullyWatched, futureNextEpisode, unwatched)
                    .forEach(testDataManager::save);

            // act && assert
            final DashboardDto result = get(DashboardApi.PATH_GET_DASHBOARD)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(result.stats())
                    .returns(5L, stats -> stats.seriesCount())
                    .returns(4L, stats -> stats.episodesWatched())
                    .returns(9L, stats -> stats.episodesTotal());
            assertThat(result.continueWatching())
                    .extracting(ContinueWatchingDto::seriesId)
                    .containsExactly(newerWatched.getId(), olderWatched.getId());
            assertThat(result.continueWatching())
                    .extracting(ContinueWatchingDto::nextEpisodeNumber)
                    .containsExactly(2, 2);
            assertThat(result.recentlyAdded()).hasSize(5);
        }

        @Test
        void should_exclude_dropped_series_from_dashboard_but_keep_its_watched_episodes_in_stats() {
            // arrange
            final Series active = SeriesFixture.createWithSeasons(1515L, 1, 2);
            setAirDates(active, LocalDate.of(2024, 1, 1));
            firstEpisode(active).markAsWatched(Instant.parse("2024-01-10T20:00:00Z"));

            final Series dropped = SeriesFixture.createWithSeasons(2020L, 1, 2);
            setAirDates(dropped, LocalDate.of(2024, 1, 1));
            firstEpisode(dropped).markAsWatched(Instant.parse("2024-01-11T20:00:00Z"));
            dropped.drop(Instant.parse("2024-02-01T00:00:00Z"));

            List.of(active, dropped).forEach(testDataManager::save);

            // act
            final DashboardDto result = get(DashboardApi.PATH_GET_DASHBOARD)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            // assert
            assertThat(result.stats())
                    .returns(1L, StatsDto::seriesCount)
                    .returns(2L, StatsDto::episodesWatched)
                    .returns(2L, StatsDto::episodesTotal);
            assertThat(result.continueWatching())
                    .extracting(ContinueWatchingDto::seriesId)
                    .containsExactly(active.getId());
            assertThat(result.recentlyAdded()).extracting(RecentlyAddedDto::id).containsExactly(active.getId());
        }

        @Test
        void should_limit_continue_watching_and_recently_added_to_six_entries() {
            // arrange
            for (int i = 0; i < 7; i++) {
                final Series series = SeriesFixture.createWithSeasons(1515L + i, 1, 2);
                series.setExtId(i + 1);
                setAirDates(series, LocalDate.of(2024, 1, 1));
                firstEpisode(series).markAsWatched(Instant.parse("2024-01-10T20:00:00Z"));
                testDataManager.save(series);
            }

            // act && assert
            final DashboardDto result = get(DashboardApi.PATH_GET_DASHBOARD)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(result.stats()).returns(7L, stats -> stats.seriesCount());
            assertThat(result.continueWatching()).hasSize(6);
            assertThat(result.recentlyAdded()).hasSize(6);
        }

        private void setAirDates(final Series series, final LocalDate startDate) {
            final List<Season> seasons = series.getSeasons();
            for (int seasonIndex = 0; seasonIndex < seasons.size(); seasonIndex++) {
                final List<Episode> episodes = seasons.get(seasonIndex).getEpisodes();
                for (int episodeIndex = 0; episodeIndex < episodes.size(); episodeIndex++) {
                    episodes.get(episodeIndex).setAirDate(startDate.plusDays(seasonIndex * 100L + episodeIndex));
                }
            }
        }

        private Episode firstEpisode(final Series series) {
            return series.getSeasons().getFirst().getEpisodes().getFirst();
        }
    }
}
