package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RemoveSeriesService {

    private final SeriesRepository seriesRepository;

    @Transactional
    public void removeById(final UUID id) {
    }
}
