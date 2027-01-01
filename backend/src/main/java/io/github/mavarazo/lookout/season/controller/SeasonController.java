package io.github.mavarazo.lookout.season.controller;

import io.github.mavarazo.lookout.api.SeasonApi;
import io.github.mavarazo.lookout.api.model.PatchWatchedRequestDto;
import io.github.mavarazo.lookout.api.model.SeasonDto;
import io.github.mavarazo.lookout.api.model.SeasonOverviewDto;
import io.github.mavarazo.lookout.season.service.GetSeasonByIdService;
import io.github.mavarazo.lookout.season.service.GetSeasonsBySeriesIdService;
import io.github.mavarazo.lookout.season.service.PatchSeasonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
public class SeasonController implements SeasonApi {

    private final GetSeasonsBySeriesIdService getSeasonsBySeriesIdService;
    private final GetSeasonByIdService getSeasonByIdService;
    private final PatchSeasonService patchSeasonService;

    @Override
    public ResponseEntity<List<SeasonOverviewDto>> getSeasons(final UUID seriesId) {
        return ResponseEntity.ok(getSeasonsBySeriesIdService.getSeasonsBySeriesId(seriesId));
    }

    @Override
    public ResponseEntity<SeasonDto> getSeason(final UUID id) {
        return ResponseEntity.ok(getSeasonByIdService.getSeasonById(id));
    }

    @Override
    public ResponseEntity<SeasonDto> patchSeason(final UUID id, final PatchWatchedRequestDto requestBody) {
        return ResponseEntity.ok(patchSeasonService.patchSeason(id, requestBody));
    }
}
