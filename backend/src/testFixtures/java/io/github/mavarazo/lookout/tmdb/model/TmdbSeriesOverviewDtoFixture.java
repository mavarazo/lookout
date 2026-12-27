package io.github.mavarazo.lookout.tmdb.model;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;
import java.util.List;

import static org.instancio.Select.all;

public final class TmdbSeriesOverviewDtoFixture {

    private static final Model<TmdbSeriesOverviewDto> MODEL = Instancio.of(TmdbSeriesOverviewDto.class)
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .toModel();

    private TmdbSeriesOverviewDtoFixture() {}

    public static InstancioApi<TmdbSeriesOverviewDto> aTmdbSeriesOverviewDto() {
        return Instancio.of(MODEL);
    }

    public static TmdbSeriesOverviewDto create() {
        return aTmdbSeriesOverviewDto().create();
    }

    public static TmdbSeriesOverviewDto create(final long seed) {
        return aTmdbSeriesOverviewDto().withSeed(seed).create();
    }

    public static InstancioApi<List<TmdbSeriesOverviewDto>> asList(final long seed, final int size) {
        return Instancio.ofList(MODEL).size(size).withSeed(seed);
    }
}
