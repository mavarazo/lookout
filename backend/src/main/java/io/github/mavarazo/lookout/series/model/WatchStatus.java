package io.github.mavarazo.lookout.series.model;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public enum WatchStatus {
    PLANNED,
    WATCHING,
    COMPLETED,
    DROPPED;

    public static WatchStatus of(
            final Instant droppedAt, final long watchedCount, final long airedCount, final boolean inProduction) {
        if (droppedAt != null) {
            return DROPPED;
        }
        if (airedCount == 0 || watchedCount == 0) {
            return PLANNED;
        }
        if (watchedCount < airedCount) {
            return WATCHING;
        }
        return inProduction ? WATCHING : COMPLETED;
    }
}
