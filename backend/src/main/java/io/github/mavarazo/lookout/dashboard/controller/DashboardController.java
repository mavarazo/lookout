package io.github.mavarazo.lookout.dashboard.controller;

import io.github.mavarazo.lookout.api.DashboardApi;
import io.github.mavarazo.lookout.api.model.DashboardDto;
import io.github.mavarazo.lookout.dashboard.service.GetDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
public class DashboardController implements DashboardApi {

    private final GetDashboardService getDashboardService;

    @Override
    public ResponseEntity<DashboardDto> getDashboard() {
        return ResponseEntity.ok(getDashboardService.getDashboard());
    }
}
