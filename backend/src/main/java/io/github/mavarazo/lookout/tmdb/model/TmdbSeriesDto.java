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
public record TmdbSeriesDto(
        int id,
        String name,
        @JsonProperty("original_name") String originalName,
        String overview,
        String tagline,
        String homepage,
        @JsonProperty("first_air_date")
        @JsonDeserialize(using = LenientLocalDateDeserializer.class)
        LocalDate firstAirDate,
        @JsonProperty("next_episode_to_air") TmdbEpisodeOverviewDto nextEpisodeToAir,
        @JsonProperty("last_air_date")
        @JsonDeserialize(using = LenientLocalDateDeserializer.class)
        LocalDate lastAirDate,
        @JsonProperty("last_episode_to_air") TmdbEpisodeOverviewDto lastEpisodeToAir,
        @JsonProperty("backdrop_path") String backdropPath,
        @JsonProperty("poster_path") String posterPath,
        List<TmdbGenreDto> genres,
        @JsonProperty("in_production") Boolean inProduction,
        String status,
        @JsonProperty("number_of_seasons") Integer numberOfSeasons,
        @JsonProperty("number_of_episodes") Integer numberOfEpisodes,
        List<TmdbSeasonOverviewDto> seasons,
        Double popularity,
        @JsonProperty("vote_average") Double voteAverage,
        @JsonProperty("vote_count") Long voteCount) {

    public TmdbSeriesDto {
        genres = genres == null ? List.of() : List.copyOf(genres);
        seasons = seasons == null ? List.of() : List.copyOf(seasons);
    }
}
