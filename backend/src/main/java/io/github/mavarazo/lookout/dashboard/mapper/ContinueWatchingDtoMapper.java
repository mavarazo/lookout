package io.github.mavarazo.lookout.dashboard.mapper;

import io.github.mavarazo.lookout.api.model.ContinueWatchingDto;
import io.github.mavarazo.lookout.dashboard.projection.ContinueWatching;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface ContinueWatchingDtoMapper {

    @Mapping(target = "backdropW500Url", source = "backdropPath", qualifiedByName = "w500Url")
    ContinueWatchingDto mapToContinueWatchingDto(ContinueWatching continueWatching);
}
