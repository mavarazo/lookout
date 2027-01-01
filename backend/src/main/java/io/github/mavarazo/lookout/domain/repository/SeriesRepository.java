package io.github.mavarazo.lookout.domain.repository;

import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface SeriesRepository extends JpaRepository<Series, UUID> {

    long countByDroppedAtIsNull();

    boolean existsByExtId(int extId);

    @Query("select s.extId from Series s where s.extId in :extIds")
    Set<Integer> findExistingExtIds(@Param("extIds") Collection<Integer> extIds);

    @Query("select s from Series s where s.inProduction = true and s.droppedAt is null")
    List<Series> findAllByInProductionAndDroppedAtIsNull();

    @Query("""
        select
            s.id as id,
            count(e) as episodeCount,
            count(e) filter (where e.watchedAt is not null) as episodeWatchedCount,
            count(e) filter (where e.airDate <= :today) as airedEpisodeCount
        from Series s
        left join s.seasons se
        left join se.episodes e
        group by s.id
        """)
    List<SeriesWatchCount> getSeriesWatchCount(@Param("today") LocalDate today);

    @Query("""
        select
            s.id as id,
            count(e) as episodeCount,
            count(e) filter (where e.watchedAt is not null) as episodeWatchedCount,
            count(e) filter (where e.airDate <= :today) as airedEpisodeCount
        from Series s
        left join s.seasons se
        left join se.episodes e
        where s.id = :id
        group by s.id
        """)
    SeriesWatchCount getSeriesWatchCount(@Param("id") UUID id, @Param("today") LocalDate today);
}
