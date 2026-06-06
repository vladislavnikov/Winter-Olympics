package com.olympics.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedalTableDTO {
    private String country;
    private long gold;
    private long silver;
    private long bronze;
    private long total;
}
