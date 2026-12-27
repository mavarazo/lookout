package io.github.mavarazo.lookout.episode.mapper;

import io.github.mavarazo.lookout.api.model.EpisodeOverviewDto;
import io.github.mavarazo.lookout.domain.entity.Episode;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface EpisodeOverviewDtoMapper {

    @Mapping(target = "isLast", source = "last")
    @Mapping(target = "stillW500Url", source = "stillPath", qualifiedByName = "w500Url")
    @Mapping(target = "watched", expression = "java(episode.isWatched())")
    EpisodeOverviewDto mapToEpisodeOverviewDto(Episode episode);
}
