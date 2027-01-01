package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.SeriesNotFoundException;
import io.github.mavarazo.lookout.series.mapper.SeriesDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetSeriesByIdService {

    private final SeriesRepository seriesRepository;
    private final Clock clock;
    private final SeriesDtoMapper seriesDtoMapper;

    public SeriesDto getSeriesById(final UUID id) {
        return seriesRepository
                .findById(id)
                .map(series -> {
                    final LocalDate today = LocalDate.ofInstant(clock.instant(), clock.getZone());
                    final SeriesWatchCount watchCount = seriesRepository.getSeriesWatchCount(series.getId(), today);
                    return seriesDtoMapper.mapToSeriesDto(series, WatchStatusResolver.resolve(series, watchCount));
                })
                .orElseThrow(() -> new SeriesNotFoundException(id));
    }
}
