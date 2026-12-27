package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.SeriesNotFoundException;
import io.github.mavarazo.lookout.series.mapper.EpisodeMapper;
import io.github.mavarazo.lookout.series.mapper.SeasonMapper;
import io.github.mavarazo.lookout.series.mapper.SeriesMapper;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RefreshSeriesService {

    private final SeriesRepository seriesRepository;

    private final SeriesMapper seriesMapper;
    private final SeasonMapper seasonMapper;
    private final EpisodeMapper episodeMapper;

    @Transactional
    public void refreshSeries(
            final UUID id, final TmdbSeriesDto tmdbSeriesDto, final List<TmdbSeasonDto> tmdbSeasonDtos) {
        final Series series = seriesRepository.findById(id).orElseThrow(() -> new SeriesNotFoundException(id));

        seriesMapper.updateSeries(series, tmdbSeriesDto);

        final Map<Integer, Season> seasonBySeasonNumber =
                series.getSeasons().stream().collect(Collectors.toMap(Season::getSeasonNumber, Function.identity()));

        tmdbSeasonDtos.forEach(tmdbSeasonDto -> {
            final Optional<Season> optionalSeason =
                    Optional.ofNullable(seasonBySeasonNumber.get(tmdbSeasonDto.seasonNumber()));

            optionalSeason.ifPresentOrElse(
                    season -> updateSeason(season, tmdbSeasonDto), () -> series.addSeason(createSeason(tmdbSeasonDto)));
        });

        final Integer lastEpisodeToAirId = tmdbSeriesDto.lastEpisodeToAir() != null
                ? tmdbSeriesDto.lastEpisodeToAir().id()
                : null;

        series.getSeasons().stream()
                .flatMap(season -> season.getEpisodes().stream())
                .forEach(episode -> episode.markAsLast(lastEpisodeToAirId));
    }

    private Season createSeason(final TmdbSeasonDto tmdbSeasonDto) {
        final Season season = seasonMapper.mapToSeason(tmdbSeasonDto);
        tmdbSeasonDto.episodes().forEach(tmdbEpisodeOverviewDto -> {
            final Episode episode = episodeMapper.mapToEpisode(tmdbEpisodeOverviewDto);
            season.addEpisode(episode);
        });
        return season;
    }

    private void updateSeason(final Season season, final TmdbSeasonDto tmdbSeasonDto) {
        seasonMapper.updateSeason(season, tmdbSeasonDto);

        final Map<Integer, Episode> episodeByEpisodeNumber =
                season.getEpisodes().stream().collect(Collectors.toMap(Episode::getEpisodeNumber, Function.identity()));

        tmdbSeasonDto.episodes().forEach(tmdbEpisodeOverviewDto -> {
            final Optional<Episode> optionalEpisode =
                    Optional.ofNullable(episodeByEpisodeNumber.get(tmdbEpisodeOverviewDto.episodeNumber()));

            optionalEpisode.ifPresentOrElse(
                    episode -> episodeMapper.updateEpisode(episode, tmdbEpisodeOverviewDto),
                    () -> season.addEpisode(episodeMapper.mapToEpisode(tmdbEpisodeOverviewDto)));
        });
    }
}
