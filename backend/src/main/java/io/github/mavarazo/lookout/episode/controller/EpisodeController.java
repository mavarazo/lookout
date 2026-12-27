package io.github.mavarazo.lookout.episode.controller;

import io.github.mavarazo.lookout.api.EpisodeApi;
import io.github.mavarazo.lookout.api.model.EpisodeOverviewDto;
import io.github.mavarazo.lookout.api.model.PatchWatchedRequestDto;
import io.github.mavarazo.lookout.episode.service.GetEpisodesBySeasonIdService;
import io.github.mavarazo.lookout.episode.service.PatchEpisodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
public class EpisodeController implements EpisodeApi {

    private final GetEpisodesBySeasonIdService getEpisodesBySeasonIdService;
    private final PatchEpisodeService patchEpisodeService;

    @Override
    public ResponseEntity<List<EpisodeOverviewDto>> getEpisodes(@PathVariable final UUID seasonId) {
        return ResponseEntity.ok(getEpisodesBySeasonIdService.getEpisodesBySeasonId(seasonId));
    }

    @Override
    public ResponseEntity<EpisodeOverviewDto> patchEpisode(
            final UUID id, final PatchWatchedRequestDto patchEpisodeRequestDto) {
        return ResponseEntity.ok(patchEpisodeService.patchEpisode(id, patchEpisodeRequestDto));
    }
}
