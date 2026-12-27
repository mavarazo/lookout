package io.github.mavarazo.lookout.discovery.mapper;

import io.github.mavarazo.lookout.api.model.PagedDiscoverySeriesOverviewDto;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.tmdb.model.TmdbPagedSeriesOverviewDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;

@Mapper(config = LookoutMapperConfig.class, uses = DiscoverySeriesOverviewDtoMapper.class)
public interface SeriesOverviewPagedResponseDtoMapper {

    @Mapping(target = "items", source = "series")
    @Mapping(target = "size", expression = "java(tmdbPagedSeriesOverviewDto.series().size())")
    @Mapping(target = "hasNext", expression = "java(page < totalPages)")
    @Mapping(target = "isLast", expression = "java(page >= totalPages)")
    PagedDiscoverySeriesOverviewDto mapToPagedDiscoverySeriesOverviewDto(
            final TmdbPagedSeriesOverviewDto tmdbPagedSeriesOverviewDto, @Context Set<Integer> alreadyAddedSeriesExtIds);
}
