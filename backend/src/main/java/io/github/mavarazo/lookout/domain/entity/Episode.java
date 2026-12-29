package io.github.mavarazo.lookout.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Episode extends AbstractAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id")
    private Season season;

    private int extId;
    private int seasonNumber;
    private int episodeNumber;
    private LocalDate airDate;
    private boolean isLast;
    private String name;
    private String overview;
    private Integer runtime;
    private String stillPath;
    private Double voteAverage;
    private Long voteCount;

    private Instant watchedAt;

    public boolean hasAiredOn(final LocalDate today) {
        return airDate != null && !airDate.isAfter(today);
    }

    public void markAsLast(final Integer extId) {
        if (extId != null) {
            setLast(extId.equals(this.extId));
        }
    }

    public boolean isWatched() {
        return watchedAt != null;
    }

    public void markAsWatched(final Instant watchedAt) {
        if (this.watchedAt == null) {
            this.watchedAt = watchedAt;
        }
    }

    public void markAsUnwatched() {
        this.watchedAt = null;
    }
}
