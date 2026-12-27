package io.github.mavarazo.lookout.series.mapper;

import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.tmdb.model.TmdbEpisodeOverviewDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = LookoutMapperConfig.class)
public interface EpisodeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "season", ignore = true)
    @Mapping(target = "extId", source = "id")
    @Mapping(target = "isLast", ignore = true)
    @Mapping(target = "watchedAt", ignore = true)
    Episode mapToEpisode(TmdbEpisodeOverviewDto tmdbEpisodeOverviewDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "season", ignore = true)
    @Mapping(target = "extId", source = "id")
    @Mapping(target = "last", ignore = true)
    @Mapping(target = "watchedAt", ignore = true)
    void updateEpisode(@MappingTarget Episode episode, TmdbEpisodeOverviewDto tmdbEpisodeOverviewDto);
}
