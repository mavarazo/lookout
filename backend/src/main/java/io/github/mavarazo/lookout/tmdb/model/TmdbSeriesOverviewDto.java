package io.github.mavarazo.lookout.tmdb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbSeriesOverviewDto(
        int id,
        String name,
        @JsonProperty("original_name") String originalName,
        String overview,
        @JsonProperty("first_air_date")
        @JsonDeserialize(using = LenientLocalDateDeserializer.class)
        LocalDate firstAirDate,
        @JsonProperty("backdrop_path") String backdropPath,
        @JsonProperty("poster_path") String posterPath,
        Double popularity,
        @JsonProperty("vote_average") Double voteAverage,
        @JsonProperty("vote_count") Long voteCount) {}
