package io.github.mavarazo.lookout.dashboard.projection;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public interface ContinueWatching {

    UUID getSeriesId();

    String getSeriesName();

    String getBackdropPath();

    long getEpisodeWatchedCount();

    long getEpisodeCount();

    UUID getNextEpisodeId();

    int getNextEpisodeSeasonNumber();

    int getNextEpisodeNumber();

    String getNextEpisodeName();

    LocalDate getNextEpisodeAirDate();

    Instant getLastWatchedAt();
}
