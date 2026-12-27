package io.github.mavarazo.lookout.episode;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.api.EpisodeApi;
import io.github.mavarazo.lookout.api.model.EpisodeOverviewDto;
import io.github.mavarazo.lookout.api.model.PatchWatchedRequestDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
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

class EpisodeApiIntegrationTests extends AbstractIntegrationTests {

    @Nested
    class GetEpisodesTests {

        @Test
        void should_return_200() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 10));

            // act && assert
            final EpisodeOverviewDto[] result = get(
                            EpisodeApi.PATH_GET_EPISODES,
                            series.getSeasons().getFirst().getId())
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            verifyAsJson(result);
        }
    }

    @Nested
    class PatchEpisodeTests {

        @Test
        void should_return_200() {
            // arrange
            final Series series = testDataManager.save(SeriesFixture.createWithSeasons(1515L, 1, 1));
            final Episode episode = series.getSeasons().getFirst().getEpisodes().getFirst();

            // act && assert
            given().contentType(ContentType.JSON)
                    .body(new PatchWatchedRequestDto(true))
                    .when()
                    .patch(EpisodeApi.PATH_PATCH_EPISODE, episode.getId())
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
                    .patch(EpisodeApi.PATH_PATCH_EPISODE, "1d968ee5-80e2-4916-821e-6a48bef1f91d")
                    .then()
                    .statusCode(HttpStatus.NOT_FOUND.value());
        }
    }
}
