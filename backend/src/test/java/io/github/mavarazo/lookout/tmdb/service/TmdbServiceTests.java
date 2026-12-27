package io.github.mavarazo.lookout.tmdb.service;

import com.github.tomakehurst.wiremock.client.WireMock;
import io.github.mavarazo.lookout.tmdb.TmdbConfig;
import io.github.mavarazo.lookout.tmdb.TmdbProperties;
import io.github.mavarazo.lookout.tmdb.model.TmdbGenreListDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbPagedSeriesOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbTrendingTimeWindow;
import org.approvaltests.Approvals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.exactly;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.notFound;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serviceUnavailable;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringJUnitConfig(classes = {TmdbService.class, TmdbServiceTests.TmdbServiceTestConfig.class})
@TestPropertySource(
        properties = {
            "lookout.tmdb.access-token=test-token",
            "lookout.tmdb.image.w500-base-url=http://localhost/w500"
        })
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "lookout.tmdb.base-url"))
class TmdbServiceTests {

    @TestConfiguration
    @EnableCaching
    @EnableConfigurationProperties(TmdbProperties.class)
    @Import(TmdbConfig.class)
    static class TmdbServiceTestConfig {

        @Bean
        public CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(
                    "tmdb_series_cache",
                    "tmdb_series_genre_cache",
                    "tmdb_series_popular_cache",
                    "tmdb_series_season_cache",
                    "tmdb_series_search_cache",
                    "tmdb_series_trending_cache");
        }
    }

    @Autowired
    private TmdbService sut;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void clearTmdbCaches() {
        WireMock.reset();
        cacheManager.getCache("tmdb_series_cache").clear();
        cacheManager.getCache("tmdb_series_genre_cache").clear();
        cacheManager.getCache("tmdb_series_popular_cache").clear();
        cacheManager.getCache("tmdb_series_season_cache").clear();
        cacheManager.getCache("tmdb_series_search_cache").clear();
        cacheManager.getCache("tmdb_series_trending_cache").clear();
    }

    @Nested
    class GetGenreTests {

        @Test
        void should_return_client_error_exception() {
            // arrange
            stubFor(get(urlPathEqualTo(TmdbService.PATH_GENRE_TV_LIST)).willReturn(notFound()));

            // act && assert
            assertThatThrownBy(() -> sut.getGenres()).isInstanceOf(HttpClientErrorException.NotFound.class);
        }

        @Test
        void should_return_server_error_exception() {
            // arrange
            stubFor(get(urlPathEqualTo(TmdbService.PATH_GENRE_TV_LIST)).willReturn(serviceUnavailable()));

            // act && assert
            assertThatThrownBy(() -> sut.getGenres()).isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);
        }

        @Test
        void should_return_genres_for_series() {
            // arrange
            stubFor(get(urlPathEqualTo(TmdbService.PATH_GENRE_TV_LIST)).willReturn(okJson("""
                {
                   "genres": [
                     {
                       "id": 10759,
                       "name": "Action & Adventure"
                     }
                   ]
                 }
                """)));

            // act
            final TmdbGenreListDto result = sut.getGenres();

            // assert
            assertThat(result).satisfies(r -> assertThat(r.genres()).hasSize(1));

            // assert cache hit
            assertThat(sut.getGenres()).isEqualTo(result);
            WireMock.verify(exactly(1), getRequestedFor(urlPathEqualTo(TmdbService.PATH_GENRE_TV_LIST)));
        }
    }

    @Nested
    class GetPopularSeriesTests {

        @Test
        void should_return_client_error_exception() {
            // arrange
            stubFor(get(urlPathEqualTo(TmdbService.PATH_TV_POPULAR)).willReturn(notFound()));

            // act && assert
            assertThatThrownBy(() -> sut.getPopularSeries(1)).isInstanceOf(HttpClientErrorException.NotFound.class);
        }

        @Test
        void should_return_server_error_exception() {
            // arrange
            stubFor(get(urlPathEqualTo(TmdbService.PATH_TV_POPULAR)).willReturn(serviceUnavailable()));

            // act && assert
            assertThatThrownBy(() -> sut.getPopularSeries(1))
                    .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);
        }

        @Test
        void should_return_first_page_of_popular_series() {
            // arrange
            stubFor(get(urlPathEqualTo(TmdbService.PATH_TV_POPULAR)).willReturn(okJson("""
                {
                  "page": 1,
                  "results": [
                    {
                      "backdrop_path": "/mAJ84W6I8I272Da87qplS2Dp9ST.jpg",
                      "first_air_date": "2023-01-23",
                      "genre_ids": [
                        9648,
                        18
                      ],
                      "id": 202250,
                      "name": "Dirty Linen",
                      "origin_country": [
                        "PH"
                      ],
                      "original_language": "tl",
                      "original_name": "Dirty Linen",
                      "overview": "To exact vengeance, a young woman infiltrates the household of an influential family as a housemaid to expose their dirty secrets. However, love will get in the way of her revenge plot.",
                      "popularity": 2797.914,
                      "poster_path": "/aoAZgnmMzY9vVy9VWnO3U5PZENh.jpg",
                      "vote_average": 5,
                      "vote_count": 13
                    }
                  ],
                  "total_pages": 2,
                  "total_results": 40
                }
                """)));

            // act
            final TmdbPagedSeriesOverviewDto result = sut.getPopularSeries(1);

            // assert
            Approvals.verify(result);
            assertThat(result)
                    .returns(1, TmdbPagedSeriesOverviewDto::page)
                    .satisfies(r -> assertThat(r.series()).hasSize(1))
                    .returns(2, TmdbPagedSeriesOverviewDto::totalPages)
                    .returns(40, TmdbPagedSeriesOverviewDto::totalElements);

            // assert cache hit
            assertThat(sut.getPopularSeries(1)).isEqualTo(result);
            WireMock.verify(exactly(1), getRequestedFor(urlPathEqualTo(TmdbService.PATH_TV_POPULAR)));
        }
    }

    @Nested
    class GetSeriesTests {

        @Test
        void should_return_series() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_TV_SERIES)).willReturn(okJson("""
                {
                    "adult": false,
                    "backdrop_path": "/6LWy0jvMpmjoS9fojNgHIKoWL05.jpg",
                    "first_air_date": "2011-04-17",
                    "genres": [
                      {
                        "id": 10765,
                        "name": "Sci-Fi & Fantasy"
                      },
                      {
                        "id": 18,
                        "name": "Drama"
                      },
                      {
                        "id": 10759,
                        "name": "Action & Adventure"
                      }
                    ],
                    "homepage": "http://www.hbo.com/game-of-thrones",
                    "id": 1399,
                    "in_production": false,
                    "last_air_date": "2019-05-19",
                    "last_episode_to_air": {
                      "id": 1551830,
                      "name": "The Iron Throne",
                      "overview": "In the aftermath of the devastating attack on King's Landing, Daenerys must face the survivors.",
                      "vote_average": 4.809,
                      "vote_count": 241,
                      "air_date": "2019-05-19",
                      "episode_number": 6,
                      "production_code": "806",
                      "runtime": 80,
                      "season_number": 8,
                      "show_id": 1399,
                      "still_path": "/zBi2O5EJfgTS6Ae0HdAYLm9o2nf.jpg"
                    },
                    "name": "Game of Thrones",
                    "next_episode_to_air": null,
                    "number_of_episodes": 73,
                    "number_of_seasons": 8,
                    "original_language": "en",
                    "original_name": "Game of Thrones",
                    "overview": "Seven noble families fight for control of the mythical land of Westeros. Friction between the houses leads to full-scale war. All while a very ancient evil awakens in the farthest north. Amidst the war, a neglected military order of misfits, the Night's Watch, is all that stands between the realms of men and icy horrors beyond.",
                    "popularity": 346.098,
                    "poster_path": "/1XS1oqL89opfnbLl8WnZY1O1uJx.jpg",
                    "seasons": [
                      {
                        "air_date": "2010-12-05",
                        "episode_count": 272,
                        "id": 3627,
                        "name": "Specials",
                        "overview": "",
                        "poster_path": "/kMTcwNRfFKCZ0O2OaBZS0nZ2AIe.jpg",
                        "season_number": 0,
                        "vote_average": 0
                      }
                    ],
                    "status": "Ended",
                    "tagline": "Winter Is Coming",
                    "type": "Scripted",
                    "vote_average": 8.438,
                    "vote_count": 21390
                  }
                """)));

            // act
            final TmdbSeriesDto result = sut.getSeries(1);

            // assert
            Approvals.verify(result);

            // assert cache hit
            assertThat(sut.getSeries(1)).isEqualTo(result);
            WireMock.verify(exactly(1), getRequestedFor(urlPathTemplate(TmdbService.PATH_TV_SERIES)));
        }

        @Test
        void should_handle_nullable_and_blank_fields() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_TV_SERIES)).willReturn(okJson("""
                {
                  "id": 42,
                  "name": "Nullable Show",
                  "overview": null,
                  "tagline": null,
                  "homepage": null,
                  "first_air_date": "",
                  "last_air_date": "",
                  "backdrop_path": null,
                  "poster_path": null,
                  "genres": null,
                  "in_production": null,
                  "status": null,
                  "number_of_seasons": null,
                  "number_of_episodes": null,
                  "seasons": null,
                  "popularity": 12.345,
                  "vote_average": null,
                  "vote_count": null
                }
                """)));

            // act
            final TmdbSeriesDto result = sut.getSeries(42);

            // assert
            assertThat(result)
                    .returns(42, TmdbSeriesDto::id)
                    .returns("Nullable Show", TmdbSeriesDto::name)
                    .returns(null, TmdbSeriesDto::firstAirDate)
                    .returns(null, TmdbSeriesDto::lastAirDate)
                    .returns(null, TmdbSeriesDto::inProduction)
                    .returns(null, TmdbSeriesDto::numberOfSeasons)
                    .returns(12.345, TmdbSeriesDto::popularity)
                    .returns(null, TmdbSeriesDto::voteAverage)
                    .returns(null, TmdbSeriesDto::voteCount)
                    .satisfies(r -> assertThat(r.genres()).isEmpty())
                    .satisfies(r -> assertThat(r.seasons()).isEmpty());
        }
    }

    @Nested
    class GetSeriesSeasonTests {

        @Test
        void should_return_series_season() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_TV_SERIES_SEASON)).willReturn(okJson("""
                {
                   "_id": "5256c89f19c2956ff6046d47",
                   "air_date": "2011-04-17",
                   "episodes": [
                     {
                       "air_date": "2011-04-17",
                       "episode_number": 1,
                       "episode_type": "standard",
                       "id": 63056,
                       "name": "Winter Is Coming",
                       "overview": "Jon Arryn, the Hand of the King, is dead. King Robert Baratheon plans to ask his oldest friend, Eddard Stark, to take Jon's place. Across the sea, Viserys Targaryen plans to wed his sister to a nomadic warlord in exchange for an army.",
                       "production_code": "101",
                       "runtime": 62,
                       "season_number": 1,
                       "show_id": 1399,
                       "still_path": "/9hGF3WUkBf7cSjMg0cdMDHJkByd.jpg",
                       "vote_average": 8.1,
                       "vote_count": 396
                       }
                   ],
                   "name": "Season 1",
                   "networks": [
                     {
                       "id": 49,
                       "logo_path": "/tuomPhY2UtuPTqqFnKMVHvSb724.png",
                       "name": "HBO",
                       "origin_country": "US"
                     }
                   ],
                   "overview": "Trouble is brewing in the Seven Kingdoms of Westeros. For the driven inhabitants of this visionary world, control of Westeros' Iron Throne holds the lure of great power. But in a land where the seasons can last a lifetime, winter is coming...and beyond the Great Wall that protects them, an ancient evil has returned. In Season One, the story centers on three primary areas: the Stark and the Lannister families, whose designs on controlling the throne threaten a tenuous peace; the dragon princess Daenerys, heir to the former dynasty, who waits just over the Narrow Sea with her malevolent brother Viserys; and the Great Wall--a massive barrier of ice where a forgotten danger is stirring.",
                   "id": 3624,
                   "poster_path": "/wgfKiqzuMrFIkU1M68DDDY8kGC1.jpg",
                   "season_number": 1,
                   "vote_average": 8.4
                 }
                """)));

            // act
            final TmdbSeasonDto result = sut.getSeason(1, 1);

            // assert
            Approvals.verify(result);

            // assert cache hit
            assertThat(sut.getSeason(1, 1)).isEqualTo(result);
            WireMock.verify(exactly(1), getRequestedFor(urlPathTemplate(TmdbService.PATH_TV_SERIES_SEASON)));
        }
    }

    @Nested
    class GetTrendingSeriesTests {

        @Test
        void should_return_client_error_exception() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_TRENDING_TV_TIME_WINDOW))
                    .willReturn(notFound()));

            // act && assert
            assertThatThrownBy(() -> sut.getTrendingSeries(TmdbTrendingTimeWindow.DAY, 1))
                    .isInstanceOf(HttpClientErrorException.NotFound.class);
        }

        @Test
        void should_return_server_error_exception() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_TRENDING_TV_TIME_WINDOW))
                    .willReturn(serviceUnavailable()));

            // act && assert
            assertThatThrownBy(() -> sut.getTrendingSeries(TmdbTrendingTimeWindow.DAY, 1))
                    .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);
        }

        @Test
        void should_return_first_page_of_trending_series() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_TRENDING_TV_TIME_WINDOW))
                    .willReturn(okJson("""
                        {
                           "page": 1,
                           "results": [
                             {
                               "adult": false,
                               "backdrop_path": "/8P15FsYcTwQZ4G5rRMd1TKD14Aq.jpg",
                               "id": 103768,
                               "name": "Sweet Tooth",
                               "original_language": "en",
                               "original_name": "Sweet Tooth",
                               "overview": "On a perilous adventure across a post-apocalyptic world, a lovable boy who's half-human and half-deer searches for a new beginning with a gruff protector.",
                               "poster_path": "/dBxxtfhC4vYrxB2fLsSxOTY2dQc.jpg",
                               "media_type": "tv",
                               "genre_ids": [
                                 18,
                                 10765
                               ],
                               "popularity": 137.498,
                               "first_air_date": "2021-06-04",
                               "vote_average": 7.928,
                               "vote_count": 1094,
                               "origin_country": [
                                 "US"
                               ]
                             }
                           ],
                           "total_pages": 2,
                           "total_results": 40
                         }
                        """)));

            // act
            final TmdbPagedSeriesOverviewDto result = sut.getTrendingSeries(TmdbTrendingTimeWindow.DAY, 1);

            // assert
            Approvals.verify(result);
            assertThat(result)
                    .returns(1, TmdbPagedSeriesOverviewDto::page)
                    .satisfies(r -> assertThat(r.series()).hasSize(1))
                    .returns(2, TmdbPagedSeriesOverviewDto::totalPages)
                    .returns(40, TmdbPagedSeriesOverviewDto::totalElements);

            // assert cache hit
            assertThat(sut.getTrendingSeries(TmdbTrendingTimeWindow.DAY, 1)).isEqualTo(result);
            WireMock.verify(exactly(1), getRequestedFor(urlPathTemplate(TmdbService.PATH_TRENDING_TV_TIME_WINDOW)));
        }
    }

    @Nested
    class SearchSeriesTests {

        @Test
        void should_return_client_error_exception() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_SEARCH_TV)).willReturn(notFound()));

            // act && assert
            assertThatThrownBy(() -> sut.searchSeries("bingo", 1))
                    .isInstanceOf(HttpClientErrorException.NotFound.class);
        }

        @Test
        void should_return_server_error_exception() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_SEARCH_TV)).willReturn(serviceUnavailable()));

            // act && assert
            assertThatThrownBy(() -> sut.searchSeries("bingo", 1))
                    .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);
        }

        @Test
        void should_return_first_page_of_search_series() {
            // arrange
            stubFor(get(urlPathTemplate(TmdbService.PATH_SEARCH_TV)).willReturn(okJson("""
                {
                  "page": 1,
                  "results": [
                    {
                      "adult": false,
                      "backdrop_path": "/bsNm9z2TJfe0WO3RedPGWQ8mG1X.jpg",
                      "genre_ids": [
                        18,
                        80
                      ],
                      "id": 1396,
                      "origin_country": [
                        "US"
                      ],
                      "original_language": "en",
                      "original_name": "Breaking Bad",
                      "overview": "When Walter White, a New Mexico chemistry teacher, is diagnosed with Stage III cancer and given a prognosis of only two years left to live. He becomes filled with a sense of fearlessness and an unrelenting desire to secure his family's financial future at any cost as he enters the dangerous world of drugs and crime.",
                      "popularity": 298.884,
                      "poster_path": "/ggFHVNu6YYI5L9pCfOacjizRGt.jpg",
                      "first_air_date": "2008-01-20",
                      "name": "Breaking Bad",
                      "vote_average": 8.879,
                      "vote_count": 11536
                    }
                  ],
                  "total_pages": 1,
                  "total_results": 1
                }
                """)));

            // act
            final TmdbPagedSeriesOverviewDto result = sut.searchSeries("bingo", 1);

            // assert
            Approvals.verify(result);
            assertThat(result)
                    .returns(1, TmdbPagedSeriesOverviewDto::page)
                    .satisfies(r -> assertThat(r.series()).hasSize(1))
                    .returns(1, TmdbPagedSeriesOverviewDto::totalPages)
                    .returns(1, TmdbPagedSeriesOverviewDto::totalElements);

            // assert cache hit
            assertThat(sut.searchSeries("bingo", 1)).isEqualTo(result);
            WireMock.verify(exactly(1), getRequestedFor(urlPathEqualTo(TmdbService.PATH_SEARCH_TV)));
        }
    }
}
