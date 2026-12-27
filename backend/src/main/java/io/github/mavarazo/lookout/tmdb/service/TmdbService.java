package io.github.mavarazo.lookout.tmdb.service;

import io.github.mavarazo.lookout.tmdb.model.TmdbGenreListDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbPagedResponse;
import io.github.mavarazo.lookout.tmdb.model.TmdbPagedSeriesOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbTrendingTimeWindow;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class TmdbService {

    public static final String PATH_GENRE_TV_LIST = "/genre/tv/list";
    public static final String PATH_TRENDING_TV_TIME_WINDOW = "/trending/tv/{timeWindow}";
    public static final String PATH_TV_POPULAR = "/tv/popular";
    public static final String PATH_SEARCH_TV = "/search/tv";
    public static final String PATH_TV_SERIES_SEASON = "/tv/{seriesId}/season/{seasonNumber}";
    public static final String PATH_TV_SERIES = "/tv/{seriesId}";

    private static final String DEFAULT_LANGUAGE = "de";

    private final RestClient tmdbClient;

    private static void requireValidPage(final int page) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be at least 1");
        }
    }

    @Cacheable(cacheNames = "tmdb_series_genre_cache", sync = true)
    public TmdbGenreListDto getGenres() {
        return get(
                uriBuilder -> uriBuilder
                        .path(PATH_GENRE_TV_LIST)
                        .queryParam("language", DEFAULT_LANGUAGE)
                        .build(),
                new ParameterizedTypeReference<>() {});
    }

    @Cacheable(value = "tmdb_series_popular_cache", sync = true)
    public TmdbPagedSeriesOverviewDto getPopularSeries(final int page) {
        requireValidPage(page);

        final TmdbPagedResponse<TmdbSeriesOverviewDto> pagedResponse = get(
                uriBuilder -> uriBuilder
                        .path(PATH_TV_POPULAR)
                        .queryParam("language", DEFAULT_LANGUAGE)
                        .queryParam("page", Math.max(page, 1))
                        .build(),
                new ParameterizedTypeReference<>() {});

        return TmdbPagedSeriesOverviewDto.of(pagedResponse);
    }

    @Cacheable(value = "tmdb_series_season_cache", sync = true)
    public TmdbSeasonDto getSeason(final int seriesId, final int seasonNumber) {
        return get(
                uriBuilder -> uriBuilder
                        .path(PATH_TV_SERIES_SEASON)
                        .queryParam("language", DEFAULT_LANGUAGE)
                        .build(seriesId, seasonNumber),
                new ParameterizedTypeReference<>() {});
    }

    @Cacheable(value = "tmdb_series_cache", sync = true)
    public TmdbSeriesDto getSeries(final int id) {
        return get(
                uriBuilder -> uriBuilder
                        .path(PATH_TV_SERIES)
                        .queryParam("language", DEFAULT_LANGUAGE)
                        .build(id),
                new ParameterizedTypeReference<>() {});
    }

    @Cacheable(value = "tmdb_series_trending_cache", sync = true)
    public TmdbPagedSeriesOverviewDto getTrendingSeries(final TmdbTrendingTimeWindow timeWindow, final int page) {
        requireValidPage(page);

        final TmdbPagedResponse<TmdbSeriesOverviewDto> pagedResponse = get(
                uriBuilder -> uriBuilder
                        .path(PATH_TRENDING_TV_TIME_WINDOW)
                        .queryParam("language", DEFAULT_LANGUAGE)
                        .queryParam("page", Math.max(page, 1))
                        .build(timeWindow.getValue()),
                new ParameterizedTypeReference<>() {});

        return TmdbPagedSeriesOverviewDto.of(pagedResponse);
    }

    @Cacheable(value = "tmdb_series_search_cache", sync = true)
    public TmdbPagedSeriesOverviewDto searchSeries(final String query, final int page) {
        requireValidPage(page);

        final TmdbPagedResponse<TmdbSeriesOverviewDto> pagedResponse = get(
                uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_TV)
                        .queryParam("query", query)
                        .queryParam("language", DEFAULT_LANGUAGE)
                        .queryParam("page", page)
                        .build(),
                new ParameterizedTypeReference<>() {});

        return TmdbPagedSeriesOverviewDto.of(pagedResponse);
    }

    private <T> T get(final Function<UriBuilder, URI> uriFunction, final ParameterizedTypeReference<T> typeReference) {
        return tmdbClient.get().uri(uriFunction).retrieve().body(typeReference);
    }
}
