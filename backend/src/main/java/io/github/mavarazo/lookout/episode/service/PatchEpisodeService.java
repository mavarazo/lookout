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

        final Instant now = clock.instant();
        final LocalDate today = LocalDate.ofInstant(now, clock.getZone());

        if (!episode.hasAiredOn(today)) {
            throw new EpisodeNotAiredException(id);
        }

        if (patchEpisodeRequestDto.watched()) {
            episode.markAsWatched(now);
        } else {
            episode.markAsUnwatched();
        }

        return episodeOverviewDtoMapper.mapToEpisodeOverviewDto(episode);
    }
}
