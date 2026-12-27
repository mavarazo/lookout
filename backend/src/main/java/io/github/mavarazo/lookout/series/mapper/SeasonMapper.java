package io.github.mavarazo.lookout.series.mapper;

import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeasonDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = LookoutMapperConfig.class)
public interface SeasonMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "series", ignore = true)
    @Mapping(target = "extId", source = "id")
    @Mapping(target = "episodes", ignore = true)
    Season mapToSeason(TmdbSeasonDto tmdbSeasonDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "extId", source = "id")
    @Mapping(target = "series", ignore = true)
    @Mapping(target = "episodes", ignore = true)
    void updateSeason(@MappingTarget Season season, TmdbSeasonDto tmdbSeasonDto);
}
