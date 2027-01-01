package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.AbstractIntegrationTests;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.entity.SeriesFixture;
import io.github.mavarazo.lookout.series.exception.SeriesNotFoundException;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.instancio.Select.field;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RefreshOutdatedSeriesServiceTests extends AbstractIntegrationTests {

    @MockitoBean
    private RefreshSeriesService refreshSeriesService;

    @Autowired
    private RefreshOutdatedSeriesService sut;

    @Test
    void should_refresh_only_non_dropped_series_in_production() {
        // arrange
        final Series seriesInProduction = testDataManager.save(
                SeriesFixture.aSeries().set(field(Series::isInProduction), true).create());

        final Series seriesNotInProduction = testDataManager.save(SeriesFixture.aSeries()
                .set(field(Series::isInProduction), false)
                .create());

        final Series seriesIsDroppedAt =
                SeriesFixture.aSeries().set(field(Series::isInProduction), true).create();
        seriesIsDroppedAt.setDroppedAt(clock.instant());
        testDataManager.save(seriesIsDroppedAt);

        final TmdbSeriesDto tmdbSeriesDto = mock(TmdbSeriesDto.class);
        when(tmdbSeriesDto.seasons()).thenReturn(List.of());
        when(tmdbService.getSeries(anyInt())).thenReturn(tmdbSeriesDto);

        // act
        sut.refresh();

        // assert
        verify(refreshSeriesService).refreshSeries(eq(seriesInProduction.getId()), eq(tmdbSeriesDto), anyList());
        verify(refreshSeriesService, never()).refreshSeries(eq(seriesNotInProduction.getId()), any(), anyList());
        verify(refreshSeriesService, never()).refreshSeries(eq(seriesIsDroppedAt.getId()), any(), anyList());
    }

    @Test
    void should_continue_when_one_series_fails() {
        // arrange
        final Series first = testDataManager.save(
                SeriesFixture.aSeries().set(field(Series::isInProduction), true).create());

        final Series second = testDataManager.save(
                SeriesFixture.aSeries().set(field(Series::isInProduction), true).create());

        final TmdbSeriesDto tmdbSeriesDto = mock(TmdbSeriesDto.class);
        when(tmdbSeriesDto.seasons()).thenReturn(List.of());
        when(tmdbService.getSeries(anyInt())).thenReturn(tmdbSeriesDto);

        doThrow(SeriesNotFoundException.class)
                .when(refreshSeriesService)
                .refreshSeries(eq(first.getId()), any(), anyList());

        // act
        sut.refresh();

        // assert
        verify(refreshSeriesService).refreshSeries(eq(second.getId()), any(), anyList());
    }
}
