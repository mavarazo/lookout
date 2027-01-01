package io.github.mavarazo.lookout.domain.entity;

import io.github.mavarazo.lookout.FixtureSupport;
import org.instancio.Instancio;
import org.instancio.InstancioApi;
import org.instancio.Model;

import java.time.LocalDate;
import java.util.List;

import static org.instancio.Select.all;
import static org.instancio.Select.field;

public final class SeriesFixture {

    private static final Model<Series> MODEL = EntityFixture.model(Series.class)
            .generate(field(Series::getExtId), gen -> gen.ints().range(1, Integer.MAX_VALUE))
            .generate(all(LocalDate.class), FixtureSupport.localDateGeneratorSpec())
            .ignore(field(Series::getDroppedAt))
            .ignore(field(Series::getSeasons))
            .toModel();

    private SeriesFixture() {}

    public static InstancioApi<Series> aSeries() {
        return Instancio.of(MODEL);
    }

    public static Series create() {
        return aSeries().create();
    }

    public static Series create(final long seed) {
        return aSeries().withSeed(seed).create();
    }

    public static InstancioApi<List<Series>> asList(final long seed, final int size) {
        return Instancio.ofList(MODEL).size(size).withSeed(seed);
    }

    public static Series createWithSeasons(final long seed, final int seasonCount, final int episodesPerSeason) {
        if (seasonCount < 0 || episodesPerSeason < 0) {
            throw new IllegalArgumentException("Counts must be >= 0");
        }

        final Series series = create(seed);
        for (int seasonNumber = 1; seasonNumber <= seasonCount; seasonNumber++) {
            final Season season = SeasonFixture.create(FixtureSupport.derivedSeed(seed, seasonNumber));
            season.setSeasonNumber(seasonNumber);

            for (int episodeNumber = 1; episodeNumber <= episodesPerSeason; episodeNumber++) {
                final Episode episode =
                        EpisodeFixture.create(FixtureSupport.derivedSeed(seed, seasonNumber, episodeNumber));
                episode.setSeasonNumber(seasonNumber);
                episode.setEpisodeNumber(episodeNumber);
                episode.setLast(seasonNumber == seasonCount && episodeNumber == episodesPerSeason);
                season.addEpisode(episode);
            }
            series.addSeason(season);
        }

        series.setNumberOfSeasons(seasonCount);
        series.setNumberOfEpisodes(seasonCount * episodesPerSeason);
        return series;
    }
}
