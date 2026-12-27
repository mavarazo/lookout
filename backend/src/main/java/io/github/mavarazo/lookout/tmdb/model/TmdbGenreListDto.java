package io.github.mavarazo.lookout.tmdb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbGenreListDto(List<TmdbGenreDto> genres) {

    public TmdbGenreListDto {
        genres = genres == null ? List.of() : List.copyOf(genres);
    }
}
