package io.github.mavarazo.lookout.series.scheduler;

import io.github.mavarazo.lookout.series.service.RefreshOutdatedSeriesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

@Component
@ConditionalOnProperty("lookout.series.refresh.cron")
@RequiredArgsConstructor
@Slf4j
public class SeriesRefreshScheduler {

    private final RefreshOutdatedSeriesService refreshOutdatedSeriesService;

    @Scheduled(cron = "${lookout.series.refresh.cron}", zone = "${lookout.time-zone}")
    public void refresh() {
        final StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            refreshOutdatedSeriesService.refresh();
        } catch (final Exception e) {
            log.error("Failed to refresh series", e);
        } finally {
            stopWatch.stop();
            log.info("Refresh finished in {} ms", stopWatch.getTotalTimeMillis());
        }
    }
}
