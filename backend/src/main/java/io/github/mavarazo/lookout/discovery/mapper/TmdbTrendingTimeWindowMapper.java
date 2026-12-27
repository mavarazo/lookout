package io.github.mavarazo.lookout.discovery.mapper;

import io.github.mavarazo.lookout.api.model.TrendingTimeWindowDto;
import io.github.mavarazo.lookout.shared.mapper.LookoutMapperConfig;
import io.github.mavarazo.lookout.tmdb.model.TmdbTrendingTimeWindow;
import org.mapstruct.Mapper;

@Mapper(config = LookoutMapperConfig.class)
public interface TmdbTrendingTimeWindowMapper {

    TmdbTrendingTimeWindow mapToTmdbTrendingTimeWindow(TrendingTimeWindowDto trendingTimeWindow);
}
