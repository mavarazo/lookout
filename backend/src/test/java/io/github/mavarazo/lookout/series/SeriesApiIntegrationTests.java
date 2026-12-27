package io.github.mavarazo.lookout.series;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.api.SeriesApi;
import io.github.mavarazo.lookout.api.model.CreateSeriesRequestDto;
import io.github.mavarazo.lookout.api.model.PagedSeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.SeriesDto;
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
import org.mockito.ArgumentMatchers;
import org.springframework.http.HttpStatus;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;
import static org.mockito.Mockito.when;

class SeriesApiIntegrationTests extends AbstractIntegrationTests {

    @Nested
    class GetSeriesTests {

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
            SeriesDto result = given().contentType(ContentType.JSON)
                    .body(new CreateSeriesRequestDto(123))
                    .when()
                    .post(SeriesApi.PATH_CREATE_SERIES)
                    .then()
                    .statusCode(HttpStatus.CREATED.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {
                    });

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
}
