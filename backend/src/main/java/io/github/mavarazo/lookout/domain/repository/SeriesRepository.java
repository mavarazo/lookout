package io.github.mavarazo.lookout.domain.repository;

import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.domain.projection.SeriesWatchCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface SeriesRepository extends JpaRepository<Series, UUID> {

    boolean existsByExtId(int extId);

    @Query("select s.extId from Series s where s.extId in :extIds")
    Set<Integer> findExistingExtIds(@Param("extIds") Collection<Integer> extIds);

    @Query("select s from Series s where s.inProduction = true")
    List<Series> findAllByInProduction();

    @Query("""
            select
                s.id as id,
                count(e) as episodeCount,
                count(e) filter (where e.watchedAt is not null) as episodeWatchedCount
            from Series s
            left join s.seasons se
            left join se.episodes e
            where s.id in :ids
            group by s.id
            """)
    List<SeriesWatchCount> getSeriesWatchCount(@Param("ids") Collection<UUID> ids);
}
