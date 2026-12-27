package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.SeriesNotFoundException;
import io.github.mavarazo.lookout.series.mapper.SeriesDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetSeriesByIdService {

    private final SeriesRepository seriesRepository;
    private final SeriesDtoMapper seriesDtoMapper;

    public SeriesDto getSeriesById(final UUID id) {
        return seriesRepository
                .findById(id)
                .map(seriesDtoMapper::mapToSeriesDto)
                .orElseThrow(() -> new SeriesNotFoundException(id));
    }
}
