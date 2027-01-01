package io.github.mavarazo.lookout.series.mapper;

import io.github.mavarazo.lookout.api.model.SeriesOverviewDto;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.series.model.WatchStatus;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface SeriesOverviewDtoMapper {

    @Mapping(target = "backdropW500Url", source = "series.backdropPath", qualifiedByName = "w500Url")
    @Mapping(target = "watchStatus", source = "watchStatus")
    SeriesOverviewDto mapToSeriesOverviewDto(
            Series series, long episodeCount, long episodeWatchedCount, WatchStatus watchStatus);
}
