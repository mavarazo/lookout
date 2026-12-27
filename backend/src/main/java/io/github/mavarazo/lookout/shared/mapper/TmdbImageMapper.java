package io.github.mavarazo.lookout.shared.mapper;

import io.github.mavarazo.lookout.tmdb.TmdbProperties;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = LookoutMapperConfig.class)
public abstract class TmdbImageMapper {

    @Setter(onMethod_ = {@Autowired})
    protected TmdbProperties tmdbProperties;

    @Named("w500Url")
    public String mapToW500(final String path) {
        final String w500BaseUrl = tmdbProperties.image().w500BaseUrl();
        if (StringUtils.isEmpty(w500BaseUrl) || StringUtils.isEmpty(path)) {
            return null;
        }
        return w500BaseUrl + path;
    }
}
