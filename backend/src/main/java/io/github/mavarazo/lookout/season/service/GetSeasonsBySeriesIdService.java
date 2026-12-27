package io.github.mavarazo.lookout.season.service;

import io.github.mavarazo.lookout.api.model.SeasonOverviewDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.repository.SeasonRepository;
import io.github.mavarazo.lookout.season.mapper.SeasonOverviewDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetSeasonsBySeriesIdService {

    private final SeasonRepository seasonRepository;
    private final SeasonOverviewDtoMapper seasonOverviewDtoMapper;

    public List<SeasonOverviewDto> getSeasonsBySeriesId(final UUID seriesId) {
        return seasonRepository.findAllBySeries_Id(seriesId).stream()
                .map(season -> {
                    final List<Episode> episodes = season.getEpisodes();

                    final int episodeCount = episodes.size();
                    final int episodeWatchedCount = Math.toIntExact(
                            episodes.stream().filter(Episode::isWatched).count());
                    final int runtimeTotal = episodes.stream()
                            .map(Episode::getRuntime)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();

                    return seasonOverviewDtoMapper.mapToSeasonOverViewDto(season, runtimeTotal, episodeCount, episodeWatchedCount);
                })
                .sorted(Comparator.comparingInt(SeasonOverviewDto::seasonNumber))
                .toList();
    }
}
