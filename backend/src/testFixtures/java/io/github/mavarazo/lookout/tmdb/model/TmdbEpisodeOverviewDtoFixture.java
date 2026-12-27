package io.github.mavarazo.lookout.tmdb.model;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;

import static org.instancio.Select.all;

public final class TmdbEpisodeOverviewDtoFixture {

    private static final Model<TmdbEpisodeOverviewDto> MODEL = Instancio.of(TmdbEpisodeOverviewDto.class)
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .toModel();

    private TmdbEpisodeOverviewDtoFixture() {}

    public static InstancioApi<TmdbEpisodeOverviewDto> aTmdbEpisodeOverviewDto() {
        return Instancio.of(MODEL);
    }

    public static TmdbEpisodeOverviewDto create() {
        return aTmdbEpisodeOverviewDto().create();
    }

    public static TmdbEpisodeOverviewDto create(final long seed) {
        return aTmdbEpisodeOverviewDto().withSeed(seed).create();
    }
}
