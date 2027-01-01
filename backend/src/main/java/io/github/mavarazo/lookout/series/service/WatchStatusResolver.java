package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import io.github.mavarazo.lookout.series.model.WatchStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static java.util.Optional.ofNullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WatchStatusResolver {

    public static WatchStatus resolve(final Series series, final SeriesWatchCount watchCount) {
        return WatchStatus.of(
                series.getDroppedAt(),
                ofNullable(watchCount)
                        .map(SeriesWatchCount::getEpisodeWatchedCount)
                        .orElse(0L),
                ofNullable(watchCount)
                        .map(SeriesWatchCount::getAiredEpisodeCount)
                        .orElse(0L),
                series.isInProduction());
    }
}
