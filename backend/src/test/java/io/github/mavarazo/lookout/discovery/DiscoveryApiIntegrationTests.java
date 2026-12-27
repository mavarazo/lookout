package io.github.mavarazo.lookout.discovery;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.api.DiscoveryApi;
import io.github.mavarazo.lookout.api.model.PagedDiscoverySeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.TrendingTimeWindowDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbPagedSeriesOverviewDtoFixture;
import io.github.mavarazo.lookout.tmdb.model.TmdbTrendingTimeWindow;
import io.restassured.common.mapper.TypeRef;
import org.apache.groovy.util.Maps;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class DiscoveryApiIntegrationTests extends AbstractIntegrationTests {

    @Nested
    class GetPopularSeriesTests {

        @Test
        void should_return_status_200_and_page_response_with_series() {
            // arrange
            when(tmdbService.getPopularSeries(1)).thenReturn(TmdbPagedSeriesOverviewDtoFixture.withSeries(1515L, 20));

            // act && assert
            final PagedDiscoverySeriesOverviewDto response = get(DiscoveryApi.PATH_GET_POPULAR_SERIES)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(response)
                    .satisfies(r -> assertThat(r.items()).hasSize(20))
                    .returns(1, PagedDiscoverySeriesOverviewDto::page)
                    .returns(20, PagedDiscoverySeriesOverviewDto::size)
                    .returns(1, PagedDiscoverySeriesOverviewDto::totalPages)
                    .returns(20L, PagedDiscoverySeriesOverviewDto::totalElements)
                    .returns(false, PagedDiscoverySeriesOverviewDto::hasNext);
        }
    }

    @Nested
    class GetTrendingSeriesTests {

        @ParameterizedTest
        @NullSource
        @EnumSource(value = TrendingTimeWindowDto.class, names = "DAY")
        void should_return_status_200_and_page_response_with_trending_series_for_day(
                final TrendingTimeWindowDto trendingTimeWindow) {
            // arrange
            when(tmdbService.getTrendingSeries(TmdbTrendingTimeWindow.DAY, 1))
                    .thenReturn(TmdbPagedSeriesOverviewDtoFixture.withSeries(1515L, 40));

            final Map<String, Object> params = trendingTimeWindow != null
                    ? Maps.of("trendingTimeWindow", trendingTimeWindow)
                    : Collections.emptyMap();

            // act && assert
            final PagedDiscoverySeriesOverviewDto response = given().queryParams(params)
                    .when()
                    .get(DiscoveryApi.PATH_GET_TRENDING_SERIES)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(response)
                    .satisfies(r -> assertThat(r.items()).hasSize(40))
                    .returns(1, PagedDiscoverySeriesOverviewDto::page)
                    .returns(40, PagedDiscoverySeriesOverviewDto::size)
                    .returns(2, PagedDiscoverySeriesOverviewDto::totalPages)
                    .returns(40L, PagedDiscoverySeriesOverviewDto::totalElements)
                    .returns(true, PagedDiscoverySeriesOverviewDto::hasNext);
        }

        @Test
        void should_return_status_200_and_page_response_with_trending_series_for_week() {
            // arrange
            when(tmdbService.getTrendingSeries(TmdbTrendingTimeWindow.WEEK, 1))
                    .thenReturn(TmdbPagedSeriesOverviewDtoFixture.withSeries(1515L, 40));

            // act && assert
            final PagedDiscoverySeriesOverviewDto response = given().queryParams(
                            "trendingTimeWindow", TrendingTimeWindowDto.WEEK)
                    .when()
                    .get(DiscoveryApi.PATH_GET_TRENDING_SERIES)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(response)
                    .satisfies(r -> assertThat(r.items()).hasSize(40))
                    .returns(1, PagedDiscoverySeriesOverviewDto::page)
                    .returns(40, PagedDiscoverySeriesOverviewDto::size)
                    .returns(2, PagedDiscoverySeriesOverviewDto::totalPages)
                    .returns(40L, PagedDiscoverySeriesOverviewDto::totalElements)
                    .returns(true, PagedDiscoverySeriesOverviewDto::hasNext);
        }
    }

    @Nested
    class SearchSeriesTests {

        @Test
        void should_return_status_200() {
            // arrange
            when(tmdbService.searchSeries("bingo", 1))
                    .thenReturn(TmdbPagedSeriesOverviewDtoFixture.withSeries(1515L, 1));

            // act && assert
            final PagedDiscoverySeriesOverviewDto response = given().queryParams("query", "bingo")
                    .get(DiscoveryApi.PATH_SEARCH_SERIES)
                    .then()
                    .statusCode(HttpStatus.OK.value())
                    .extract()
                    .body()
                    .as(new TypeRef<>() {});

            assertThat(response)
                    .satisfies(r -> assertThat(r.items()).hasSize(1))
                    .returns(1, PagedDiscoverySeriesOverviewDto::page)
                    .returns(1, PagedDiscoverySeriesOverviewDto::size)
                    .returns(1, PagedDiscoverySeriesOverviewDto::totalPages)
                    .returns(1L, PagedDiscoverySeriesOverviewDto::totalElements)
                    .returns(false, PagedDiscoverySeriesOverviewDto::hasNext);
        }
    }
}
