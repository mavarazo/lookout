package io.github.mavarazo.lookout.season.service;

import io.github.mavarazo.lookout.api.model.PatchWatchedRequestDto;
import io.github.mavarazo.lookout.api.model.SeasonDto;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.repository.SeasonRepository;
import io.github.mavarazo.lookout.season.exception.SeasonNotFoundException;
import io.github.mavarazo.lookout.season.mapper.SeasonDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatchSeasonService {

    private final SeasonRepository seasonRepository;
    private final SeasonDtoMapper seasonDtoMapper;
    private final Clock clock;

    @Transactional
    public SeasonDto patchSeason(final UUID id, final PatchWatchedRequestDto requestBody) {
        final Season season = seasonRepository.findById(id).orElseThrow(() -> new SeasonNotFoundException(id));

        final LocalDate today = LocalDate.now(clock);
        final Instant now = Instant.now(clock);

        season.getEpisodes().stream()
                .filter(episode ->
                        episode.getAirDate() != null && !episode.getAirDate().isAfter(today))
                .forEach(episode -> {
                    if (requestBody.watched()) {
                        episode.markAsWatched(now);
                    } else {
                        episode.markAsUnwatched();
                    }
                });

        return seasonDtoMapper.mapToSeasonDto(seasonRepository.save(season));
    }
}
