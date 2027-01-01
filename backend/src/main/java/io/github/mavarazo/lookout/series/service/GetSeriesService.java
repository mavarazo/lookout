package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.api.model.PagedSeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.SeriesOverviewDto;
import io.github.mavarazo.lookout.api.model.SeriesSortDto;
import io.github.mavarazo.lookout.api.model.WatchStatusDto;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.mapper.SeriesOverviewDtoMapper;
import io.github.mavarazo.lookout.series.model.WatchStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetSeriesService {

    private final SeriesRepository seriesRepository;
    private final Clock clock;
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

    public PagedSeriesOverviewDto getSeries(
            final int page, final int pageSize, final SeriesSortDto seriesSort, final WatchStatusDto watchStatus) {
        final List<Series> allSeries = seriesRepository.findAll(toSort(seriesSort));

        final LocalDate today = LocalDate.ofInstant(clock.instant(), clock.getZone());
        final Map<UUID, SeriesWatchCount> watchCountById = seriesRepository.getSeriesWatchCount(today).stream()
                .collect(Collectors.toUnmodifiableMap(SeriesWatchCount::getId, Function.identity()));

        final List<SeriesOverviewDto> result = allSeries.stream()
                .map(series -> {
                    final SeriesWatchCount watchCount = watchCountById.get(series.getId());
                    return Map.entry(series, WatchStatusResolver.resolve(series, watchCount));
                })
                .filter(entry -> watchStatus == null
                        ? entry.getValue() != WatchStatus.DROPPED
                        : entry.getValue().name().equals(watchStatus.name()))
                .map(entry -> {
                    final Series series = entry.getKey();
                    final SeriesWatchCount counts = watchCountById.get(series.getId());
                    return seriesOverviewDtoMapper.mapToSeriesOverviewDto(
                            series,
                            ofNullable(counts)
                                    .map(SeriesWatchCount::getEpisodeCount)
                                    .orElse(0L),
                            ofNullable(counts)
                                    .map(SeriesWatchCount::getEpisodeWatchedCount)
                                    .orElse(0L),
                            entry.getValue());
                })
                .toList();

        final long totalElements = result.size();
        final int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        final int from = Math.min((page - 1) * pageSize, (int) totalElements);
        final int to = Math.min(from + pageSize, (int) totalElements);
        final boolean hasNext = to < totalElements;

        return new PagedSeriesOverviewDto(
                page, pageSize, totalPages, totalElements, hasNext, !hasNext, result.subList(from, to));
    }
}
