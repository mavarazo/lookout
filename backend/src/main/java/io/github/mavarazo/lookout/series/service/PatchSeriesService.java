package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.api.model.PatchSeriesRequestDto;
import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.PatchSeriesBadRequestException;
import io.github.mavarazo.lookout.series.exception.SeriesNotFoundException;
import io.github.mavarazo.lookout.series.mapper.SeriesDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatchSeriesService {

    private final SeriesRepository seriesRepository;
    private final Clock clock;
    private final SeriesDtoMapper seriesDtoMapper;

    @Transactional
    public SeriesDto patchSeries(final UUID id, final PatchSeriesRequestDto patchSeriesRequestDto) {
        if (patchSeriesRequestDto.watched() == null && patchSeriesRequestDto.dropped() == null) {
            throw new PatchSeriesBadRequestException();
        }

        final Series series = seriesRepository.findById(id).orElseThrow(() -> new SeriesNotFoundException(id));

        final Instant now = clock.instant();
        final LocalDate today = LocalDate.ofInstant(now, clock.getZone());

        markAsWatched(series, patchSeriesRequestDto.watched(), now, today);
        drop(series, patchSeriesRequestDto.dropped(), now);

        final SeriesWatchCount watchCount = seriesRepository.getSeriesWatchCount(series.getId(), today);
        return seriesDtoMapper.mapToSeriesDto(series, WatchStatusResolver.resolve(series, watchCount));
    }

    private void markAsWatched(final Series series, final Boolean watched, final Instant now, final LocalDate today) {
        if (watched != null) {
            series.markEpisodesAsWatched(watched, now, today);
        }
    }

    private void drop(final Series series, final Boolean dropped, final Instant now) {
        if (dropped != null) {
            if (dropped) {
                series.drop(now);
            } else {
                series.undrop();
            }
        }
    }
}
