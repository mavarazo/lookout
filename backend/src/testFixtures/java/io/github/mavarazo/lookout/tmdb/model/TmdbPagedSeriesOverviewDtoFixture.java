package io.github.mavarazo.lookout.tmdb.model;

import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import static org.instancio.Select.field;

public final class TmdbPagedSeriesOverviewDtoFixture {

    private static final Model<TmdbPagedSeriesOverviewDto> MODEL = Instancio.of(TmdbPagedSeriesOverviewDto.class)
            .ignore(field(TmdbPagedSeriesOverviewDto::series))
            .toModel();

    private TmdbPagedSeriesOverviewDtoFixture() {}

    public static InstancioApi<TmdbPagedSeriesOverviewDto> aTmdbPagedSeriesOverviewDto() {
        return Instancio.of(MODEL);
    }

    public static TmdbPagedSeriesOverviewDto create() {
        return aTmdbPagedSeriesOverviewDto().create();
    }

    public static TmdbPagedSeriesOverviewDto create(final long seed) {
        return aTmdbPagedSeriesOverviewDto().withSeed(seed).create();
    }

    public static TmdbPagedSeriesOverviewDto withSeries(final long seed, final int seriesCount) {
        if (seriesCount < 0) {
            throw new IllegalArgumentException("Counts must be >= 0");
        }

        return create(seed).toBuilder()
                .series(TmdbSeriesOverviewDtoFixture.asList(seed, seriesCount).create())
                .page(1)
                .totalPages(Math.ceilDiv(seriesCount, 20))
                .totalElements(seriesCount)
                .build();
    }
}
