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

        final Instant now = clock.instant();
        final LocalDate today = LocalDate.ofInstant(now, clock.getZone());

        season.markEpisodesAsWatched(requestBody.watched(), now, today);

        return seasonDtoMapper.mapToSeasonDto(season);
    }
}
