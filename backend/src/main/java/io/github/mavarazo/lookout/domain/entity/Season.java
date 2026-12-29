package io.github.mavarazo.lookout.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Season extends AbstractAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id")
    private Series series;

    private int extId;
    private int seasonNumber;
    private LocalDate airDate;
    private String name;
    private String overview;
    private String posterPath;
    private Double voteAverage;

    @OneToMany(mappedBy = "season", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Episode> episodes = new ArrayList<>();

    public void addEpisode(final Episode episode) {
        episode.setSeason(this);
        episodes.add(episode);
    }

    public void markEpisodesAsWatched(final boolean watched, final Instant now, final LocalDate today) {
        episodes.stream().filter(e -> e.hasAiredOn(today)).forEach(e -> {
            if (watched) {
                e.markAsWatched(now);
            } else {
                e.markAsUnwatched();
            }
        });
    }
}
