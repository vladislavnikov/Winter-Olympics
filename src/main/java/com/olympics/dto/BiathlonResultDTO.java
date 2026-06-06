package com.olympics.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BiathlonResultDTO {
    private Long id;

    @NotNull(message = "Athlete is required")
    private Long athleteId;
    private String athleteName;

    @NotNull(message = "Competition is required")
    private Long competitionId;

    @DecimalMin(value = "0.001", message = "Ski time must be positive")
    private Double skiTime;

    @Min(value = 0, message = "Missed shots cannot be negative")
    private Integer missedShots;

    private boolean dnf;
    private Double penaltyTime;
    private Double totalTime;
    private Integer rank;
}
