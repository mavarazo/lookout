package io.github.mavarazo.lookout.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Series extends AbstractAuditEntity {

    private int extId;
    private String name;
    private String originalName;
    private String overview;
    private String tagline;
    private String homepage;
    private LocalDate firstAirDate;
    private LocalDate lastAirDate;
    private String backdropPath;
    private String posterPath;
    private boolean inProduction;
    private String status;
    private Integer numberOfSeasons;
    private Integer numberOfEpisodes;
    private Double popularity;
    private Double voteAverage;
    private Long voteCount;

    @OneToMany(mappedBy = "series", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Season> seasons = new ArrayList<>();

    public void addSeason(final Season season) {
        season.setSeries(this);
        seasons.add(season);
    }
}
