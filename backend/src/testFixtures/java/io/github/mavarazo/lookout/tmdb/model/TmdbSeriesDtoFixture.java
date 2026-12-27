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

public final class TmdbSeriesDtoFixture {

    private static final Model<TmdbSeriesDto> MODEL = Instancio.of(TmdbSeriesDto.class)
            .ignore(field(TmdbSeriesDto::nextEpisodeToAir))
            .ignore(field(TmdbSeriesDto::lastEpisodeToAir))
            .ignore(field(TmdbSeriesDto::seasons))
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .toModel();

    private TmdbSeriesDtoFixture() {}

    public static InstancioApi<TmdbSeriesDto> aTmdbSeriesDto() {
        return Instancio.of(MODEL);
    }

    public static TmdbSeriesDto create() {
        return aTmdbSeriesDto().create();
    }

    public static TmdbSeriesDto create(final long seed) {
        return aTmdbSeriesDto().withSeed(seed).create();
    }

    public static TmdbSeriesDto createWithSeasons(final long seed, final int seasonCount, final int episodesPerSeason) {
        if (seasonCount < 0 || episodesPerSeason < 0) {
            throw new IllegalArgumentException("Counts must be >= 0");
        }

        final List<TmdbSeasonOverviewDto> tmdbSeasonOverviewDtos = new ArrayList<>();
        for (int seasonNumber = 1; seasonNumber <= seasonCount; seasonNumber++) {
            final TmdbSeasonOverviewDto tmdbSeasonOverviewDto =
                    TmdbSeasonOverviewDtoFixture.create(FixtureSupport.derivedSeed(seed, seasonNumber)).toBuilder()
                            .seasonNumber(seasonNumber)
                            .build();
            tmdbSeasonOverviewDtos.add(tmdbSeasonOverviewDto);
        }

        return create(seed).toBuilder()
                .seasons(tmdbSeasonOverviewDtos)
                .numberOfSeasons(seasonCount)
                .numberOfEpisodes(seasonCount * episodesPerSeason)
                .build();
    }
}
