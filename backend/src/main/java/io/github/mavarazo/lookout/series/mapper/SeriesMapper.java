package io.github.mavarazo.lookout.series.mapper;

import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = LookoutMapperConfig.class)
public interface SeriesMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "extId", source = "id")
    @Mapping(target = "seasons", ignore = true)
    @Mapping(target = "inProduction", expression = "java(Boolean.TRUE.equals(tmdbSeriesDto.inProduction()))")
    @Mapping(target = "droppedAt", ignore = true)
    Series mapToSeries(TmdbSeriesDto tmdbSeriesDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "extId", ignore = true)
    @Mapping(target = "seasons", ignore = true)
    @Mapping(target = "inProduction", expression = "java(Boolean.TRUE.equals(tmdbSeriesDto.inProduction()))")
    @Mapping(target = "droppedAt", ignore = true)
    void updateSeries(@MappingTarget Series series, TmdbSeriesDto tmdbSeriesDto);
}
