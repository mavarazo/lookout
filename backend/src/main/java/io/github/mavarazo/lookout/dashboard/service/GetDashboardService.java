package io.github.mavarazo.lookout.dashboard.service;

import io.github.mavarazo.lookout.api.model.ContinueWatchingDto;
import io.github.mavarazo.lookout.api.model.DashboardDto;
import io.github.mavarazo.lookout.api.model.RecentlyAddedDto;
import io.github.mavarazo.lookout.api.model.StatsDto;
import io.github.mavarazo.lookout.dashboard.mapper.ContinueWatchingDtoMapper;
import io.github.mavarazo.lookout.dashboard.mapper.RecentlyAddedDtoMapper;
import io.github.mavarazo.lookout.dashboard.repository.DashboardRepository;
import io.github.mavarazo.lookout.domain.repository.EpisodeRepository;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetDashboardService {

    private final Clock clock;
    private final DashboardRepository dashboardRepository;
    private final SeriesRepository seriesRepository;
    private final EpisodeRepository episodeRepository;
    private final ContinueWatchingDtoMapper continueWatchingDtoMapper;
    private final RecentlyAddedDtoMapper recentlyAddedDtoMapper;

    public DashboardDto getDashboard() {
        final StatsDto statsDto = getStats();
        final List<ContinueWatchingDto> continueWatching = getContinueWatching();
        final List<RecentlyAddedDto> recentlyAdded = getRecentlyAddedSeries();

        return new DashboardDto(statsDto, continueWatching, recentlyAdded);
    }

    private StatsDto getStats() {
        final long seriesCount = seriesRepository.countByDroppedAtIsNull();
        final long episodesWatched = episodeRepository.countWatched();
        final long episodesTotal = episodeRepository.countActiveSeriesEpisodes();

        return new StatsDto(seriesCount, episodesWatched, episodesTotal);
    }

    private List<ContinueWatchingDto> getContinueWatching() {
        return dashboardRepository.getAllContinueWatching(LocalDate.now(clock), PageRequest.of(0, 6)).stream()
                .map(continueWatchingDtoMapper::mapToContinueWatchingDto)
                .toList();
    }

    private List<RecentlyAddedDto> getRecentlyAddedSeries() {
        return dashboardRepository.getAllAllRecentlyAdded(PageRequest.of(0, 6)).stream()
                .map(recentlyAddedDtoMapper::mapToRecentlyAddedDto)
                .toList();
    }
}
