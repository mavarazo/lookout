package io.github.mavarazo.lookout.tmdb.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TmdbPagedSeriesOverviewDto(int page, List<TmdbSeriesOverviewDto> series, int totalPages, int totalElements) {

    public static TmdbPagedSeriesOverviewDto of(final TmdbPagedResponse<TmdbSeriesOverviewDto> pagedResponse) {
        if (pagedResponse == null) {
            return new TmdbPagedSeriesOverviewDto(1, List.of(), 0, 0);
        }

        return new TmdbPagedSeriesOverviewDto(
                pagedResponse.page(),
                pagedResponse.results(),
                pagedResponse.totalPages(),
                pagedResponse.totalResults());
    }

    public TmdbPagedSeriesOverviewDto {
        series = series == null ? List.of() : List.copyOf(series);
    }
}
