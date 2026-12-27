package io.github.mavarazo.lookout.tmdb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDate;

@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbEpisodeOverviewDto(
        int id,
        @JsonProperty("season_number") int seasonNumber,
        @JsonProperty("episode_number") int episodeNumber,
        @JsonProperty("air_date")
        @JsonDeserialize(using = LenientLocalDateDeserializer.class)
        LocalDate airDate,
        String name,
        String overview,
        Integer runtime,
        @JsonProperty("still_path") String stillPath,
        @JsonProperty("vote_average") Double voteAverage,
        @JsonProperty("vote_count") Long voteCount) {}
