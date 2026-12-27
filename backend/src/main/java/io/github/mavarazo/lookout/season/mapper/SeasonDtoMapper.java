package io.github.mavarazo.lookout.season.mapper;

import io.github.mavarazo.lookout.api.model.SeasonDto;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface SeasonDtoMapper {

    @Mapping(target = "seriesId", source = "series.id")
    @Mapping(target = "posterW500Url", source = "posterPath", qualifiedByName = "w500Url")
    SeasonDto mapToSeasonDto(Season season);
}
