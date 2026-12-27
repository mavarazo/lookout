package io.github.mavarazo.lookout.episode.service;

import io.github.mavarazo.lookout.api.model.EpisodeOverviewDto;
import io.github.mavarazo.lookout.api.model.PatchWatchedRequestDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.repository.EpisodeRepository;
import io.github.mavarazo.lookout.episode.exception.EpisodeNotAiredException;
import io.github.mavarazo.lookout.episode.exception.EpisodeNotFoundException;
import io.github.mavarazo.lookout.episode.mapper.EpisodeOverviewDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatchEpisodeService {

    private final EpisodeRepository episodeRepository;
    private final EpisodeOverviewDtoMapper episodeOverviewDtoMapper;
    private final Clock clock;

    @Transactional
    public EpisodeOverviewDto patchEpisode(final UUID id, final PatchWatchedRequestDto patchEpisodeRequestDto) {
        final Episode episode = episodeRepository.findById(id).orElseThrow(() -> new EpisodeNotFoundException(id));

        final LocalDate today = LocalDate.now(clock);
        if (episode.getAirDate() == null || episode.getAirDate().isAfter(today)) {
            throw new EpisodeNotAiredException(id);
        }

        if (patchEpisodeRequestDto.watched()) {
            episode.markAsWatched(Instant.now(clock));
        } else {
            episode.markAsUnwatched();
        }
        return episodeOverviewDtoMapper.mapToEpisodeOverviewDto(episodeRepository.save(episode));
    }
}
