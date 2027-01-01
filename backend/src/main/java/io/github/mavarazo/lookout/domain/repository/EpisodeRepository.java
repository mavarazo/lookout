package io.github.mavarazo.lookout.domain.repository;

import io.github.mavarazo.lookout.domain.entity.Episode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EpisodeRepository extends JpaRepository<Episode, UUID> {

    @Query("select count(e) from Episode e where e.watchedAt is not null")
    long countWatched();

    @Query("select count(e) from Episode e where e.season.series.droppedAt is null")
    long countActiveSeriesEpisodes();

    List<Episode> findAllBySeason_Id(UUID seasonId);
}
