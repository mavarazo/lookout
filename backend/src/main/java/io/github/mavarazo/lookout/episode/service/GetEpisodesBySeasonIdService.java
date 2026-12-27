package io.github.mavarazo.lookout.episode.service;

import io.github.mavarazo.lookout.api.model.EpisodeOverviewDto;
import io.github.mavarazo.lookout.domain.repository.EpisodeRepository;
import io.github.mavarazo.lookout.episode.mapper.EpisodeOverviewDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetEpisodesBySeasonIdService {

    private final EpisodeRepository episodeRepository;
    private final EpisodeOverviewDtoMapper episodeOverviewDtoMapper;

    public List<EpisodeOverviewDto> getEpisodesBySeasonId(final UUID seasonId) {
        return episodeRepository.findAllBySeason_Id(seasonId).stream()
                .map(episodeOverviewDtoMapper::mapToEpisodeOverviewDto)
                .sorted(Comparator.comparingInt(EpisodeOverviewDto::episodeNumber))
                .toList();
    }
}
