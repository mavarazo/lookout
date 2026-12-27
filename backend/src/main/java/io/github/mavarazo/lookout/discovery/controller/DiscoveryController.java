package io.github.mavarazo.lookout.discovery.controller;

import io.github.mavarazo.lookout.api.DiscoveryApi;
import io.github.mavarazo.lookout.api.model.PagedDiscoverySeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.TrendingTimeWindowDto;
import io.github.mavarazo.lookout.discovery.service.GetPopularSeriesService;
import io.github.mavarazo.lookout.discovery.service.GetTrendingSeriesService;
import io.github.mavarazo.lookout.discovery.service.SearchSeriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
public class DiscoveryController implements DiscoveryApi {

    private final GetPopularSeriesService getPopularSeriesService;
    private final SearchSeriesService searchSeriesService;
    private final GetTrendingSeriesService getTrendingSeriesService;

    @Override
    public ResponseEntity<PagedDiscoverySeriesOverviewDto> getPopularSeries(final Integer page) {
        final PagedDiscoverySeriesOverviewDto seriesOverviewPagedResponseDto =
                getPopularSeriesService.getPopularSeries(page);
        return ResponseEntity.ok(seriesOverviewPagedResponseDto);
    }

    @Override
    public ResponseEntity<PagedDiscoverySeriesOverviewDto> getTrendingSeries(
            final Integer page, final TrendingTimeWindowDto trendingTimeWindow) {
        final PagedDiscoverySeriesOverviewDto seriesOverviewPagedResponseDto =
                getTrendingSeriesService.getTrendingSeries(trendingTimeWindow, page);
        return ResponseEntity.ok(seriesOverviewPagedResponseDto);
    }

    @Override
    public ResponseEntity<PagedDiscoverySeriesOverviewDto> searchSeries(final String query, final Integer page) {
        final PagedDiscoverySeriesOverviewDto seriesOverviewPagedResponseDto =
                searchSeriesService.searchSeries(query, page);
        return ResponseEntity.ok(seriesOverviewPagedResponseDto);
    }
}
