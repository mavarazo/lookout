package io.github.mavarazo.lookout.domain.projection;

import java.util.UUID;

public interface SeriesWatchCount {

    UUID getId();

    Long getEpisodeCount();

    Long getAiredEpisodeCount();

    Long getEpisodeWatchedCount();
}
