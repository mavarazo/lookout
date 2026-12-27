package io.github.mavarazo.lookout.discovery.service;

import io.github.mavarazo.lookout.api.model.PagedDiscoverySeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.TrendingTimeWindowDto;
import io.github.mavarazo.lookout.discovery.mapper.SeriesOverviewPagedResponseDtoMapper;
import io.github.mavarazo.lookout.discovery.mapper.TmdbTrendingTimeWindowMapper;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.tmdb.model.TmdbPagedSeriesOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesOverviewDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbTrendingTimeWindow;
import io.github.mavarazo.lookout.tmdb.service.TmdbService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GetTrendingSeriesService {

    private final TmdbTrendingTimeWindowMapper tmdbTrendingTimeWindowMapper;
    private final TmdbService tmdbService;
    private final SeriesRepository seriesRepository;
    private final SeriesOverviewPagedResponseDtoMapper seriesOverviewPagedResponseDtoMapper;

    public PagedDiscoverySeriesOverviewDto getTrendingSeries(
            final TrendingTimeWindowDto trendingTimeWindow, final int page) {
        final TmdbTrendingTimeWindow tmdbTrendingTimeWindow =
                tmdbTrendingTimeWindowMapper.mapToTmdbTrendingTimeWindow(trendingTimeWindow);
        final TmdbPagedSeriesOverviewDto tmdbPagedSeriesOverviewDto =
                tmdbService.getTrendingSeries(tmdbTrendingTimeWindow, page);

        final List<Integer> ids = tmdbPagedSeriesOverviewDto.series().stream()
                .map(TmdbSeriesOverviewDto::id)
                .toList();
        final Set<Integer> alreadyAddedSeriesExtIds = seriesRepository.findExistingExtIds(ids);

        return seriesOverviewPagedResponseDtoMapper.mapToPagedDiscoverySeriesOverviewDto(
                tmdbPagedSeriesOverviewDto, alreadyAddedSeriesExtIds);
    }
}
