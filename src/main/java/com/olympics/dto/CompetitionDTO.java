package com.olympics.dto;

import com.olympics.entity.CompetitionType;
import com.olympics.entity.Gender;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompetitionDTO {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotNull(message = "Type is required")
    private CompetitionType type;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @Min(value = 14, message = "Minimum age must be at least 14")
    @Max(value = 50, message = "Minimum age cannot exceed 50")
    private int minAge;

    // Biathlon fields
    private Integer numLaps;
    private Integer shootingStages;
    @Min(value = 1) private Integer penaltySeconds;

    // Slalom fields
    @Min(value = 1) private Integer qualifiersPerRun2;
}
