package io.github.mavarazo.lookout.season;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.api.model.PatchWatchedRequestDto;
import io.github.mavarazo.lookout.api.model.SeasonDto;
import io.github.mavarazo.lookout.api.model.SeasonOverviewDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.entity.SeriesFixture;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

class SeasonApiIntegrationTests extends AbstractIntegrationTests {

    @Nested
    class GetSeasonsTests {

        static final String GET_SEASON_LIST_PATH = "/v1/series/{seriesId}/seasons";

        @Test
        void should_return_status_200() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 10));

            // act && assert
            final SeasonOverviewDto[] result = get(GET_SEASON_LIST_PATH, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }

        @Test
        void should_ignore_missing_runtime_when_calculating_runtime_total() {
            // arrange
            final Series series = SeriesFixture.createWithSeasons(1515L, 1, 2);
            series.getSeasons().getFirst().getEpisodes().forEach(episode -> episode.setRuntime(null));
            testDataManager.save(series);

            // act && assert
            final SeasonOverviewDto[] result = get(GET_SEASON_LIST_PATH, series.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(result).singleElement().returns(0, SeasonOverviewDto::runtimeTotal);
        }
    }

    @Nested
    class GetSeasonTests {

        static final String GET_SEASON_PATH = "/v1/seasons/{id}";

        @Test
        void should_return_200() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 10));
            final Season season = series.getSeasons().getFirst();

            // act && assert
            final SeasonDto result = get(GET_SEASON_PATH, season.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }

        @Test
        void should_return_404() {
            // act && assert
            get(GET_SEASON_PATH, "a4ddeafe-2a1a-4a34-a8b5-836c9b39d3a4")
                    .then()
                    .statusCode(HttpStatus.NOT_FOUND.value());
        }
    }

    @Nested
    class PatchSeasonTests {

        private static final String PATCH_SEASON_PATH = "/v1/seasons/{id}";

        @Test
        void should_return_200() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 1));
            final Season season = series.getSeasons().getFirst();

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchWatchedRequestDto(true))
                    .when()
                    .patch(PATCH_SEASON_PATH, season.getId())
                    .then()
                    .statusCode(HttpStatus.OK.value());

            assertThat(testDataManager.findAll(Episode.class)).singleElement().returns(true, Episode::isWatched);
        }

        @Test
        void should_return_404() {
            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchWatchedRequestDto(true))
                    .when()
                    .patch(PATCH_SEASON_PATH, "1d968ee5-80e2-4916-821e-6a48bef1f91d")
                    .then()
                    .statusCode(HttpStatus.NOT_FOUND.value());
        }
    }
}
