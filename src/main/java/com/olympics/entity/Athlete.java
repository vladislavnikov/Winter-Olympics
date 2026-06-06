package com.olympics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "athletes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Athlete extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private String country;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role")
    private UserRole userRole;

    @Column(name = "keycloak_user_id", unique = true)
    private String keycloakUserId;
}
