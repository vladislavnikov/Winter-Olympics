package com.olympics.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ski_slalom_results")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SkiSlalomResult extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_id", nullable = false)
    private Athlete athlete;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id", nullable = false)
    private Competition competition;

    private Double run1Time;
    private Double run2Time;
    private boolean dnfRun1 = false;
    private boolean dnfRun2 = false;

    public Double getTotalTime() {
        if (dnfRun1 || dnfRun2 || run1Time == null || run2Time == null) return null;
        return Math.round((run1Time + run2Time) * 1000.0) / 1000.0;
    }
}
