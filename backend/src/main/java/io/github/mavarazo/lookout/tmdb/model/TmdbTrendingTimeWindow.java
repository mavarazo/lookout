package io.github.mavarazo.lookout.tmdb.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TmdbTrendingTimeWindow {
    DAY("day"),
    WEEK("week");

    private final String value;
}
