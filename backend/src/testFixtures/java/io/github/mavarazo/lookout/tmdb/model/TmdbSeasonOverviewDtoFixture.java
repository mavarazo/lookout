package io.github.mavarazo.lookout.tmdb.model;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;

import static org.instancio.Select.all;

public final class TmdbSeasonOverviewDtoFixture {

    private static final Model<TmdbSeasonOverviewDto> MODEL = Instancio.of(TmdbSeasonOverviewDto.class)
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .toModel();

    private TmdbSeasonOverviewDtoFixture() {}

    public static InstancioApi<TmdbSeasonOverviewDto> aTmdbSeasonOverviewDto() {
        return Instancio.of(MODEL);
    }

    public static TmdbSeasonOverviewDto create() {
        return aTmdbSeasonOverviewDto().create();
    }

    public static TmdbSeasonOverviewDto create(final long seed) {
        return aTmdbSeasonOverviewDto().withSeed(seed).create();
    }
}
