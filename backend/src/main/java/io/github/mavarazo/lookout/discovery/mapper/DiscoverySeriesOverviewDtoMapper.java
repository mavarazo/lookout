package io.github.mavarazo.lookout.discovery.mapper;

import io.github.mavarazo.lookout.api.model.DiscoverySeriesOverviewDto;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.shared.mapper.TmdbImageMapper;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesOverviewDto;
import org.mapstruct.AnnotateWith;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Service;

import java.util.Set;

@Mapper(config = LookoutMapperConfig.class, uses = TmdbImageMapper.class)
@AnnotateWith(value = Service.class, elements = @AnnotateWith.Element(strings = "discoverySeriesOverviewDtoMapper"))
public interface DiscoverySeriesOverviewDtoMapper {

    @Mapping(target = "extId", source = "id")
    @Mapping(target = "backdropW500Url", source = "backdropPath", qualifiedByName = "w500Url")
    @Mapping(target = "posterW500Url", source = "posterPath", qualifiedByName = "w500Url")
    @Mapping(
            target = "isAlreadyAdded",
            expression = "java(alreadyAddedSeriesExtIds.contains(tmdbSeriesOverviewDto.id()))")
    DiscoverySeriesOverviewDto mapToSeriesDto(
            TmdbSeriesOverviewDto tmdbSeriesOverviewDto, @Context Set<Integer> alreadyAddedSeriesExtIds);
}
