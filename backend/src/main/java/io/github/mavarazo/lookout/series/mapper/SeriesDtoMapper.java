package io.github.mavarazo.lookout.series.mapper;

import io.github.mavarazo.lookout.api.model.SeriesDto;
import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.series.model.WatchStatus;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
public interface SeriesDtoMapper {

    @Mapping(target = "backdropW500Url", source = "series.backdropPath", qualifiedByName = "w500Url")
    @Mapping(target = "posterW500Url", source = "series.posterPath", qualifiedByName = "w500Url")
    @Mapping(target = "watchStatus", source = "watchStatus")
    SeriesDto mapToSeriesDto(Series series, WatchStatus watchStatus);
}
