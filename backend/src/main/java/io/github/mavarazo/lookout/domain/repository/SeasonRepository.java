package io.github.mavarazo.lookout.domain.repository;

import io.github.mavarazo.lookout.domain.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SeasonRepository extends JpaRepository<Season, UUID> {

    public List<Season> findAllBySeries_Id(UUID seriesId);
}
