package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.SeriesNotFoundException;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import io.github.mavarazo.lookout.tmdb.service.TmdbService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshOutdatedSeriesService {

    private final SeriesRepository seriesRepository;
    private final TmdbService tmdbService;
    private final RefreshSeriesService refreshSeriesService;

    @CacheEvict(
            cacheNames = {"tmdb_series_cache", "tmdb_series_season_cache"},
            beforeInvocation = true)
    public void refresh() {
        final List<Series> series = seriesRepository.findAllByInProductionAndDroppedAtIsNull();
        for (final Series s : series) {
            try {

                final TmdbSeriesDto tmdbSeriesDto = tmdbService.getSeries(s.getExtId());
                final List<TmdbSeasonDto> tmdbSeasonDtos = tmdbSeriesDto.seasons().stream()
                        .map(tmdbSeasonOverviewDto ->
                                tmdbService.getSeason(tmdbSeriesDto.id(), tmdbSeasonOverviewDto.seasonNumber()))
                        .toList();

                refreshSeriesService.refreshSeries(s.getId(), tmdbSeriesDto, tmdbSeasonDtos);
            } catch (final SeriesNotFoundException e) {
                log.warn("Series with ID '{}' no longer exists, skipping", s.getId());
            } catch (final RestClientException e) {
                log.warn("Could not refresh series with ID '{}'", s.getId(), e);
            }
        }
    }
}
