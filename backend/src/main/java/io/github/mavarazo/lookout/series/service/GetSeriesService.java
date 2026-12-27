package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.api.model.PagedSeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.SeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.SeriesSortDto;
import io.github.mavarazo.lookout.domain.entity.AbstractAuditEntity;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.mapper.SeriesOverviewDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetSeriesService {

    private final SeriesRepository seriesRepository;
    private final SeriesOverviewDtoMapper seriesOverviewDtoMapper;

    private static Sort toSort(final SeriesSortDto seriesSort) {
        final Sort sortByCreatedDesc = Sort.by(
                Sort.Order.desc(Series::getCreatedAt).nullsLast(),
                Sort.Order.asc(Series::getName).nullsLast());

        if (seriesSort == null) {
            return sortByCreatedDesc;
        }

        return switch (seriesSort) {
            case RECENTLY_ADDED -> sortByCreatedDesc;
            case TITLE_ASC ->
                Sort.by(
                        Sort.Order.asc(Series::getName).nullsLast(),
                        Sort.Order.desc(Series::getCreatedAt).nullsLast());
            case FIRST_AIRED_DESC ->
                Sort.by(
                        Sort.Order.desc(Series::getFirstAirDate).nullsLast(),
                        Sort.Order.asc(Series::getName).nullsLast());
            case FIRST_AIRED_ASC ->
                Sort.by(
                        Sort.Order.asc(Series::getFirstAirDate).nullsLast(),
                        Sort.Order.asc(Series::getName).nullsLast());
            case POPULARITY_DESC ->
                Sort.by(
                        Sort.Order.desc(Series::getPopularity).nullsLast(),
                        Sort.Order.asc(Series::getName).nullsLast());
        };
    }

    public PagedSeriesOverviewDto getSeries(final int page, final int pageSize, final SeriesSortDto seriesSort) {
        final PageRequest pageable = PageRequest.of(page - 1, pageSize, toSort(seriesSort));
        final Page<Series> result = seriesRepository.findAll(pageable);

        final Map<UUID, SeriesWatchCount> seriesWatchCounts = seriesRepository
                .getSeriesWatchCount(
                        result.get().map(AbstractAuditEntity::getId).collect(Collectors.toUnmodifiableSet()))
                .stream()
                .collect(Collectors.toUnmodifiableMap(SeriesWatchCount::getId, Function.identity()));

        final List<SeriesOverviewDto> seriesOverviewDtos = result.getContent().stream()
                .map(series -> mapToSeriesOverviewDto(series, seriesWatchCounts.get(series.getId())))
                .toList();

        return new PagedSeriesOverviewDto(
                page,
                pageSize,
                result.getTotalPages(),
                result.getTotalElements(),
                result.hasNext(),
                result.isLast(),
                seriesOverviewDtos);
    }

    private SeriesOverviewDto mapToSeriesOverviewDto(final Series series, final SeriesWatchCount seriesWatchCounts) {
        final long episodeCount = seriesWatchCounts != null && seriesWatchCounts.getEpisodeCount() != null
                ? seriesWatchCounts.getEpisodeCount()
                : 0L;
        final long episodeWatchedCount = seriesWatchCounts != null && seriesWatchCounts.getEpisodeWatchedCount() != null
                ? seriesWatchCounts.getEpisodeWatchedCount()
                : 0L;

        return seriesOverviewDtoMapper.mapToSeriesOverviewDto(series, episodeCount, episodeWatchedCount);
    }
}
