package com.olympics.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "biathlon_results")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BiathlonResult extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_id", nullable = false)
    private Athlete athlete;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id", nullable = false)
    private Competition competition;

    private Double skiTime;
    private Integer missedShots;
    private boolean dnf = false;

    public Double getPenaltyTime() {
        if (missedShots == null || competition == null) return 0.0;
        return missedShots * (competition.getPenaltySeconds() != null ? competition.getPenaltySeconds() : 60.0);
    }

    public Double getTotalTime() {
        if (dnf || skiTime == null) return null;
        return Math.round((skiTime + getPenaltyTime()) * 1000.0) / 1000.0;
    }
}
