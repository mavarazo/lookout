package io.github.mavarazo.lookout.domain.entity;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;

import static org.instancio.Select.all;
import static org.instancio.Select.field;

public final class SeasonFixture {

    private static final Model<Season> MODEL = EntityFixture.model(Season.class)
            .ignore(field(Season::getSeries))
            .ignore(field(Season::getEpisodes))
            .generate(field(Season::getExtId), gen -> gen.ints().range(1, Integer.MAX_VALUE))
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .toModel();

    private SeasonFixture() {}

    public static InstancioApi<Season> aSeason() {
        return Instancio.of(MODEL);
    }

    public static Season create() {
        return aSeason().create();
    }

    public static Season create(final long seed) {
        return aSeason().withSeed(seed).create();
    }
}
