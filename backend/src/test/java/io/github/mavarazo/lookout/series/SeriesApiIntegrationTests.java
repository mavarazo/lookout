package io.github.mavarazo.lookout.series;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.api.SeriesApi;
import io.github.mavarazo.lookout.api.model.CreateSeriesRequestDto;
import io.github.mavarazo.lookout.api.model.PagedSeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.PatchSeriesRequestDto;
import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.api.model.WatchStatusDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.entity.SeriesFixture;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDtoFixture;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDtoFixture;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.ArgumentMatchers;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;
import static org.mockito.Mockito.when;

class SeriesApiIntegrationTests extends AbstractIntegrationTests {

    @Nested
    class GetSeriesListTests {

        @Test
        void should_return_status_200_and_list_of_series() {
            // arrange
            testDataManager.save(SeriesFixture.asList(1515L, 10).create());

            // act && assert
            final PagedSeriesOverviewDto result = given().queryParam("pageSize", 5)
                    .get(SeriesApi.PATH_GET_SERIES_LIST)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }

        @ParameterizedTest
        @NullSource
        @EnumSource(value = WatchStatusDto.class)
        void should_filter_series_by_watch_status_and_exclude_dropped_by_default(final WatchStatusDto watchStatus) {
            final Series planned = series(1L, false, 0, 3);

            final Series watchingPartial = series(2L, false, 1, 3); // half-way through an ended show

            final Series watchingCaughtUp = series(3L, true, 3, 3); // caught up, still in production

            final Series completed = series(4L, false, 3, 3);

            final Series dropped = series(5L, false, 1, 3);
            dropped.drop(Instant.parse("2024-02-01T00:00:00Z"));

            final Series completedWithFutureEpisode = series(6L, false, 2, 3);
            completedWithFutureEpisode
                    .getSeasons()
                    .getFirst()
                    .getEpisodes()
                    .getLast()
                    .setAirDate(LocalDate.now(clock).plusDays(5)); // third episode not aired yet

            List.of(planned, watchingPartial, watchingCaughtUp, completed, dropped, completedWithFutureEpisode)
                    .forEach(testDataManager::save);

            // act && assert
            final Map<String, Object> params = new HashMap<>();
            params.put("pageSize", 50);
            if (watchStatus != null) {
                params.put("watchStatus", watchStatus.name());
            }

            final PagedSeriesOverviewDto result = given().queryParams(params)
                    .get(SeriesApi.PATH_GET_SERIES_LIST)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            if (watchStatus == null) {
                verifyAsJson(result);
            } else {
                verifyAsJson(result, watchStatus.name());
            }
        }

        private Series series(
                final long seed, final boolean inProduction, final int watchedCount, final int episodeCount) {
            final Series series = SeriesFixture.createWithSeasons(seed, 1, episodeCount);
            series.setInProduction(inProduction);
            final LocalDate today = LocalDate.now(clock);
            final List<Episode> episodes = series.getSeasons().getFirst().getEpisodes();
            for (int i = 0; i < episodes.size(); i++) {
                episodes.get(i).setAirDate(today.minusDays(10 - i));
                if (i < watchedCount) {
                    episodes.get(i).markAsWatched(Instant.parse("2024-01-10T20:00:00Z"));
                }
            }
            return series;
        }
    }

    @Nested
    class GetSeriesTests {

        @Test
        void should_return_status_200_and_series() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.create(1515L));

            // act && assert
            final SeriesDto result = get(SeriesApi.PATH_GET_SERIES, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }

        @Test
        void should_return_status_404() {
            // act && assert
            get(SeriesApi.PATH_GET_SERIES, "8b2c2bdb-1b44-4e2c-9503-ccaf3aa90435")
                    .then()
                    .statusCode(HttpStatus.NOT_FOUND.value());
        }
    }

    @Nested
    class CreateSeriesTests {

        @Test
        void should_return_status_201_and_created_series() {
            // arrange
            when(tmdbService.getSeries(ArgumentMatchers.anyInt()))
                    .thenReturn(TmdbSeriesDtoFixture.createWithSeasons(1515L, 2, 2));

            when(tmdbService.getSeason(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt()))
                    .thenAnswer(
                            invocation -> TmdbSeasonDtoFixture.createWithEpisodes(1515L, invocation.getArgument(1), 2));

            // act && assert
            final SeriesDto result = given().contentType(ContentType.JSON)
                    .body(new CreateSeriesRequestDto(123))
                    .when()
                    .post(SeriesApi.PATH_CREATE_SERIES)
                    .then()
                    .statusCode(HttpStatus.CREATED.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(result).isNotNull();

            assertThat(testDataManager.findAll(Series.class)).hasSize(1);
            assertThat(testDataManager.findAll(Season.class)).hasSize(2);
            assertThat(testDataManager.findAll(Episode.class)).hasSize(4);
        }

        @Test
        void should_return_status_409_when_series_already_in_watchlist() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.aSeries()
                    .withSeed(1515L)
                    .set(field(Series::getExtId), 123)
                    .create());

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new CreateSeriesRequestDto(series.getExtId()))
                    .when()
                    .post(SeriesApi.PATH_CREATE_SERIES)
                    .then()
                    .statusCode(HttpStatus.CONFLICT.value());
        }
    }

    @Nested
    class PatchSeriesTests {

        @Test
        void should_return_status_200_when_mark_series_as_watched() {
            // arrange
            final Series series = SeriesFixture.createWithSeasons(1515L, 1, 10);
            series.drop(clock.instant());
            testDataManager.save(series);

            assertThat(testDataManager.findAll(Episode.class))
                    .allSatisfy(episode -> assertThat(episode.isWatched()).isFalse());

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchSeriesRequestDto(Boolean.TRUE, null))
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value());

            assertThat(testDataManager.findAll(Episode.class))
                    .allSatisfy(episode -> assertThat(episode.isWatched()).isTrue());

            assertThat(testDataManager.findById(Series.class, series.getId())).returns(true, Series::isDropped);
        }

        @Test
        void should_return_status_200_when_mark_series_as_unwatched() {
            // arrange
            final Instant now = clock.instant();
            final LocalDate today = LocalDate.ofInstant(now, clock.getZone());

            final Series series = SeriesFixture.createWithSeasons(1515L, 1, 10);
            series.markEpisodesAsWatched(true, now, today);
            series.drop(now);
            testDataManager.save(series);

            assertThat(testDataManager.findAll(Episode.class))
                    .allSatisfy(episode -> assertThat(episode.isWatched()).isTrue());

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchSeriesRequestDto(Boolean.FALSE, null))
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value());

            assertThat(testDataManager.findAll(Episode.class))
                    .allSatisfy(episode -> assertThat(episode.isWatched()).isFalse());

            assertThat(testDataManager.findById(Series.class, series.getId())).returns(true, Series::isDropped);
        }

        @Test
        void should_return_status_200_when_drop_series() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.create(1515L));

            assertThat(testDataManager.findById(Series.class, series.getId())).returns(false, Series::isDropped);

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchSeriesRequestDto(null, Boolean.TRUE))
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value());

            assertThat(testDataManager.findById(Series.class, series.getId())).returns(true, Series::isDropped);
        }

        @Test
        void should_return_status_200_when_undrop_series() {
            // arrange
            final Series series = SeriesFixture.create(1515L);
            series.drop(clock.instant());
            testDataManager.save(series);

            assertThat(testDataManager.findById(Series.class, series.getId())).returns(true, Series::isDropped);

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchSeriesRequestDto(null, Boolean.FALSE))
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value());

            assertThat(testDataManager.findById(Series.class, series.getId())).returns(false, Series::isDropped);
        }

        @Test
        void should_return_status_400_when_request_body_is_null() {
            // act && assert
            given().contentType(ContentType.JSON)
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, "73a0cc3e-4158-452a-b650-d91febb74da5")
                    .then()
                    .statusCode(HttpStatus.BAD_REQUEST.value());
        }

        @Test
        void should_return_status_400_when_request_body_is_empty() {
            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchSeriesRequestDto(null, null))
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, "73a0cc3e-4158-452a-b650-d91febb74da5")
                    .then()
                    .statusCode(HttpStatus.BAD_REQUEST.value());
        }

        @Test
        void should_return_status_404() {
            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchSeriesRequestDto(null, Boolean.FALSE))
                    .when()
                    .patch(SeriesApi.PATH_PATCH_SERIES, "f5354282-e58e-4374-a883-979d30103176")
                    .then()
                    .statusCode(HttpStatus.NOT_FOUND.value());
        }
    }
}
