package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.api.model.CreateSeriesRequestDto;
import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.SeriesConflictException;
import io.github.mavarazo.lookout.series.mapper.SeriesDtoMapper;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import io.github.mavarazo.lookout.tmdb.service.TmdbService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddSeriesToWatchlistService {

    private final SeriesRepository seriesRepository;
    private final TmdbService tmdbService;
    private final CreateSeriesService createSeriesService;
    private final Clock clock;
    private final SeriesDtoMapper seriesDtoMapper;

    public SeriesDto create(final CreateSeriesRequestDto createSeriesRequestDto) {
        if (seriesRepository.existsByExtId(createSeriesRequestDto.extId())) {
            throw new SeriesConflictException(createSeriesRequestDto.extId());
        }

        final TmdbSeriesDto tmdbSeriesDto = tmdbService.getSeries(createSeriesRequestDto.extId());
        final List<TmdbSeasonDto> tmdbSeasonDtos = tmdbSeriesDto.seasons().stream()
                .map(tmdbSeasonOverviewDto ->
                        tmdbService.getSeason(tmdbSeriesDto.id(), tmdbSeasonOverviewDto.seasonNumber()))
                .toList();

        final Series series = createSeriesService.create(tmdbSeriesDto, tmdbSeasonDtos);

        final LocalDate today = LocalDate.ofInstant(clock.instant(), clock.getZone());
        final SeriesWatchCount watchCount = seriesRepository.getSeriesWatchCount(series.getId(), today);

        return seriesDtoMapper.mapToSeriesDto(series, WatchStatusResolver.resolve(series, watchCount));
    }
}
