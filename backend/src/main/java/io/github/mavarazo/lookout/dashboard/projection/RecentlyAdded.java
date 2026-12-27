package io.github.mavarazo.lookout.dashboard.projection;

import java.util.UUID;

public interface RecentlyAdded {

    UUID getId();

    String getName();

    String getBackdropPath();

    long getEpisodeWatchedCount();

    long getEpisodeCount();
}
