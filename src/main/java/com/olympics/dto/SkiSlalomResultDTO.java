package com.olympics.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SkiSlalomResultDTO {
    private Long id;

    @NotNull(message = "Athlete is required")
    private Long athleteId;
    private String athleteName;

    @NotNull(message = "Competition is required")
    private Long competitionId;

    @DecimalMin(value = "0.001", message = "Run 1 time must be positive")
    private Double run1Time;
    private Double run2Time;
    private boolean dnfRun1;
    private boolean dnfRun2;
    private Double totalTime;
    private Integer rank;
}
