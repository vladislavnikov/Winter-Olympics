package com.olympics.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competitions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Competition extends BaseEntity{

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompetitionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(name = "min_age", nullable = false)
    private int minAge;

    @Column(name = "num_laps")
    private Integer numLaps;

    @Column(name = "shooting_stages")
    private Integer shootingStages;

    @Column(name = "penalty_seconds")
    private Integer penaltySeconds;

    @Column(name = "qualifiers_per_run2")
    private Integer qualifiersPerRun2;
}
