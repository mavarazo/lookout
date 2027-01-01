package io.github.mavarazo.lookout.domain.entity;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;

import static org.instancio.Select.all;
import static org.instancio.Select.field;

public final class EpisodeFixture {

    private static final Model<Episode> MODEL = EntityFixture.model(Episode.class)
            .generate(field(Episode::getExtId), gen -> gen.ints().range(1, Integer.MAX_VALUE))
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .ignore(field(Episode::getSeason))
            .ignore(field(Episode::getWatchedAt))
            .ignore(field(Episode::isLast))
            .toModel();

    private EpisodeFixture() {}

    public static InstancioApi<Episode> anEpisode() {
        return Instancio.of(MODEL);
    }

    public static Episode create() {
        return anEpisode().create();
    }

    public static Episode create(final long seed) {
        return anEpisode().withSeed(seed).create();
    }
}
