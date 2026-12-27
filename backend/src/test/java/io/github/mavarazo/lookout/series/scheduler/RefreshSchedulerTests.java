package io.github.mavarazo.lookout.series.scheduler;

import io.github.mavarazo.lookout.series.service.RefreshOutdatedSeriesService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RefreshSchedulerTests {

    @Mock
    private RefreshOutdatedSeriesService refreshOutdatedSeriesService;

    @InjectMocks
    private SeriesRefreshScheduler sut;

    @Test
    void should_refresh_outdated_series() {
        // act
        sut.refresh();

        // assert
        verify(refreshOutdatedSeriesService).refresh();
    }
}
