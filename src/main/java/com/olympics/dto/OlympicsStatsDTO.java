package com.olympics.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OlympicsStatsDTO {
    private double averageAge;
    private String youngestMedalistName;
    private String oldestMedalistName;
    private List<MedalTableDTO> medalTable;
}
