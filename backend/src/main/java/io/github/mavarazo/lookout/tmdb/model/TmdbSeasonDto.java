package io.github.mavarazo.lookout.tmdb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDate;
import java.util.List;

@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbSeasonDto(
        int id,
        @JsonProperty("season_number") int seasonNumber,
        @JsonProperty("air_date")
        @JsonDeserialize(using = LenientLocalDateDeserializer.class)
        LocalDate airDate,
        String name,
        String overview,
        @JsonProperty("poster_path") String posterPath,
        List<TmdbEpisodeOverviewDto> episodes,
        @JsonProperty("vote_average") Double voteAverage) {

    public TmdbSeasonDto {
        episodes = episodes == null ? List.of() : List.copyOf(episodes);
    }
}
