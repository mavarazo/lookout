package io.github.mavarazo.lookout.dashboard.repository;

import io.github.mavarazo.lookout.dashboard.projection.ContinueWatching;
import io.github.mavarazo.lookout.dashboard.projection.RecentlyAdded;
import io.github.mavarazo.lookout.domain.entity.Series;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@org.springframework.stereotype.Repository
public interface DashboardRepository extends Repository<Series, UUID> {

    @Query(value = """
        select
            s.id as "seriesId",
            s.name as "seriesName",
            s.backdrop_path as "backdropPath",
            count(e.id) filter (where e.watched_at is not null) as "episodeWatchedCount",
            count(e.id) as "episodeCount",
            next_episode.id as "nextEpisodeId",
            next_episode.season_number as "nextEpisodeSeasonNumber",
            next_episode.episode_number as "nextEpisodeNumber",
            next_episode.name as "nextEpisodeName",
            next_episode.air_date as "nextEpisodeAirDate",
            max(e.watched_at) as "lastWatchedAt"
        from series s
        join season se on se.series_id = s.id
        join episode e on e.season_id = se.id
        join lateral (
            select candidate.*
            from season next_season
            join episode candidate on candidate.season_id = next_season.id
            where next_season.series_id = s.id
              and candidate.air_date <= :today
              and candidate.watched_at is null
            order by candidate.season_number, candidate.episode_number
            limit 1
        ) next_episode on true
        where s.dropped_at is null
        group by
            s.id, s.name, s.backdrop_path,
            next_episode.id, next_episode.season_number,
            next_episode.episode_number, next_episode.name,
            next_episode.air_date
        having count(e.id) filter (where e.watched_at is not null) > 0
        order by max(e.watched_at) desc
        """, nativeQuery = true)
    List<ContinueWatching> getAllContinueWatching(@Param("today") LocalDate today, Pageable pageable);

    @Query(value = """
        select
            s.id as "id",
            s.name as "name",
            s.backdrop_path as "backdropPath",
            count(e.id) filter (where e.watched_at is not null) as "episodeWatchedCount",
            count(e.id) as "episodeCount"
        from series s
        left join season se on se.series_id = s.id
        left join episode e on e.season_id = se.id
        where s.dropped_at is null
        group by s.id, s.name, s.backdrop_path, s.created_at
        order by s.created_at desc
        """, nativeQuery = true)
    List<RecentlyAdded> getAllAllRecentlyAdded(Pageable pageable);
}
