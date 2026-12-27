package io.github.mavarazo.lookout.series.controller;

import io.github.mavarazo.lookout.api.SeriesApi;
import io.github.mavarazo.lookout.api.model.CreateSeriesRequestDto;
import io.github.mavarazo.lookout.api.model.PagedSeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.api.model.SeriesSortDto;
import io.github.mavarazo.lookout.series.service.AddSeriesToWatchlistService;
import io.github.mavarazo.lookout.series.service.GetSeriesByIdService;
import io.github.mavarazo.lookout.series.service.GetSeriesService;
import io.github.mavarazo.lookout.series.service.RemoveSeriesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
public class SeriesController implements SeriesApi {

    private final GetSeriesService getSeriesService;
    private final GetSeriesByIdService getSeriesByIdService;
    private final AddSeriesToWatchlistService addSeriesToWatchlistService;
    private final RemoveSeriesService removeSeriesService;

    @Override
    public ResponseEntity<PagedSeriesOverviewDto> getSeriesList(final Integer page, final Integer pageSize, @Nullable final SeriesSortDto seriesSort) {
        return ResponseEntity.ok(getSeriesService.getSeries(page, pageSize, seriesSort));
    }

    @Override
    public ResponseEntity<SeriesDto> getSeries(@PathVariable final UUID id) {
        return ResponseEntity.ok(getSeriesByIdService.getSeriesById(id));
    }



    @Override
    public ResponseEntity<SeriesDto> createSeries(@Valid @RequestBody final CreateSeriesRequestDto createSeriesDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addSeriesToWatchlistService.create(createSeriesDto));
    }

    @Override
    public ResponseEntity<Void> removeSeries(@PathVariable final UUID id) {
        removeSeriesService.removeById(id);
        return ResponseEntity.noContent().build();
    }
}
