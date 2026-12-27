package io.github.mavarazo.lookout.tmdb.model;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.instancio.Select.all;
import static org.instancio.Select.field;

public final class TmdbSeasonDtoFixture {

    private static final Model<TmdbSeasonDto> MODEL = Instancio.of(TmdbSeasonDto.class)
            .ignore(field(TmdbSeasonDto::episodes))
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .toModel();

    private TmdbSeasonDtoFixture() {}

    public static InstancioApi<TmdbSeasonDto> aTmdbSeasonDto() {
        return Instancio.of(MODEL);
    }

    public static TmdbSeasonDto create() {
        return aTmdbSeasonDto().create();
    }

    public static TmdbSeasonDto create(final long seed) {
        return aTmdbSeasonDto().withSeed(seed).create();
    }

    public static TmdbSeasonDto createWithEpisodes(
            final long seed, final int seasonNumber, final int episodesPerSeason) {
        if (episodesPerSeason < 0) {
            throw new IllegalArgumentException("Counts must be >= 0");
        }

        final List<TmdbEpisodeOverviewDto> tmdbEpisodeOverviewDtos = new ArrayList<>();
        for (int episodeNumber = 1; episodeNumber <= episodesPerSeason; episodeNumber++) {
            final TmdbEpisodeOverviewDto tmdbSeasonOverviewDto =
                    TmdbEpisodeOverviewDtoFixture.create(FixtureSupport.derivedSeed(seed, seasonNumber, episodeNumber))
                            .toBuilder()
                            .seasonNumber(seasonNumber)
                            .episodeNumber(episodeNumber)
                            .build();
            tmdbEpisodeOverviewDtos.add(tmdbSeasonOverviewDto);
        }

        return create(FixtureSupport.derivedSeed(seed, seasonNumber)).toBuilder()
                .seasonNumber(seasonNumber)
                .episodes(tmdbEpisodeOverviewDtos)
                .build();
    }
}
