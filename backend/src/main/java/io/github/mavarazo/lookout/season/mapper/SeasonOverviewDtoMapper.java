package io.github.mavarazo.lookout.season.mapper;

import io.github.mavarazo.lookout.api.model.SeasonOverviewDto;
import io.github.mavarazo.lookout.domain.entity.Season;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface SeasonOverviewDtoMapper {

    @Mapping(target = "posterW500Url", source = "season.posterPath", qualifiedByName = "w500Url")
    SeasonOverviewDto mapToSeasonOverViewDto(
            Season season, int runtimeTotal, int episodeCount, int episodeWatchedCount);
}
