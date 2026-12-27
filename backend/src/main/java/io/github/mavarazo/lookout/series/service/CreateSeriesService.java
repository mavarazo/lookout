package io.github.mavarazo.lookout.series.service;

import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.repository.SeriesRepository;
import io.github.mavarazo.lookout.series.exception.SeriesConflictException;
import io.github.mavarazo.lookout.series.mapper.EpisodeMapper;
import io.github.mavarazo.lookout.series.mapper.SeasonMapper;
import io.github.mavarazo.lookout.series.mapper.SeriesMapper;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreateSeriesService {

    private final SeriesRepository seriesRepository;
    private final SeriesMapper seriesMapper;
    private final SeasonMapper seasonMapper;
    private final EpisodeMapper episodeMapper;

    public Series create(final TmdbSeriesDto tmdbSeriesDto, final List<TmdbSeasonDto> tmdbSeasonDtos) {
        final Series series = seriesMapper.mapToSeries(tmdbSeriesDto);
        addSeasons(series, tmdbSeasonDtos);

        final Integer lastEpisodeToAirExtId = tmdbSeriesDto.lastEpisodeToAir() != null
                ? tmdbSeriesDto.lastEpisodeToAir().id()
                : null;

        series.getSeasons().stream()
                .flatMap(season -> season.getEpisodes().stream())
                .forEach(episode -> episode.markAsLast(lastEpisodeToAirExtId));

        try {
            return seriesRepository.saveAndFlush(series);
        } catch (final DataIntegrityViolationException e) {
            throw new SeriesConflictException(tmdbSeriesDto.id());
        }
    }

    private void addSeasons(final Series series, final List<TmdbSeasonDto> tmdbSeasonDtos) {
        tmdbSeasonDtos.forEach(tmdbSeasonDto -> {
            final Season season = seasonMapper.mapToSeason(tmdbSeasonDto);
            series.addSeason(season);

            tmdbSeasonDto.episodes().forEach(tmdbEpisodeOverviewDto -> {
                final Episode episode = episodeMapper.mapToEpisode(tmdbEpisodeOverviewDto);
                season.addEpisode(episode);
            });
        });
    }
}
