package io.github.mavarazo.lookout.dashboard.mapper;

import io.github.mavarazo.lookout.api.model.RecentlyAddedDto;
import io.github.mavarazo.lookout.dashboard.projection.RecentlyAdded;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface RecentlyAddedDtoMapper {

    @Mapping(target = "backdropW500Url", source = "backdropPath", qualifiedByName = "w500Url")
    RecentlyAddedDto mapToRecentlyAddedDto(RecentlyAdded recentlyAdded);
}
