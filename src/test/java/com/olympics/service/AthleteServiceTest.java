package com.olympics.service;

import com.olympics.dto.AthleteDTO;
import com.olympics.entity.*;
import com.olympics.exception.AccessDeniedException;
import com.olympics.exception.ResourceNotFoundException;
import com.olympics.mapper.OlympicsMapper;
import com.olympics.repository.AthleteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AthleteServiceTest {

    @Mock private AthleteRepository athleteRepository;
    @Mock private OlympicsMapper mapper;
    @InjectMocks private AthleteService athleteService;

    private Athlete athlete;
    private Athlete adminAthlete;
    private AthleteDTO athleteDTO;

    @BeforeEach
    void setUp() {
        athlete = new Athlete();
        athlete.setId(1L);
        athlete.setName("Ivan Ivanov");
        athlete.setCountry("Bulgaria");
        athlete.setGender(Gender.MALE);
        athlete.setDateOfBirth(LocalDate.of(2004, 2, 10));
        athlete.setKeycloakUserId("kc-001");
        athlete.setUserRole(UserRole.ATHLETE);

        adminAthlete = new Athlete();
        adminAthlete.setId(2L);
        adminAthlete.setName("Admin User");
        adminAthlete.setCountry("Unknown");
        adminAthlete.setKeycloakUserId("kc-admin");
        adminAthlete.setUserRole(UserRole.ADMIN);

        athleteDTO = new AthleteDTO();
        athleteDTO.setId(1L);
        athleteDTO.setName("Ivan Ivanov");
        athleteDTO.setCountry("Bulgaria");
        athleteDTO.setGender(Gender.MALE);
        athleteDTO.setDateOfBirth(LocalDate.of(2004, 2, 10));
        athleteDTO.setKeycloakUserId("kc-001");
        athleteDTO.setUserRole(UserRole.ATHLETE);
    }

    @Test
    void findAll_returnsOnlyAthletes_notAdmins() {
        when(athleteRepository.findAll()).thenReturn(List.of(athlete, adminAthlete));
        when(mapper.toAthleteDTO(athlete)).thenReturn(athleteDTO);

        List<AthleteDTO> result = athleteService.findAll();

        assertEquals(1, result.size());
        assertEquals("Ivan Ivanov", result.get(0).getName());
        verify(mapper, never()).toAthleteDTO(adminAthlete);
    }

    @Test
    void findAll_nullUserRole_notIncluded() {
        Athlete nullRole = new Athlete();
        nullRole.setId(3L);
        nullRole.setName("No Role");
        nullRole.setUserRole(null);

        when(athleteRepository.findAll()).thenReturn(List.of(nullRole));

        List<AthleteDTO> result = athleteService.findAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        when(athleteRepository.findAll()).thenReturn(List.of());

        assertTrue(athleteService.findAll().isEmpty());
    }

    @Test
    void findById_existingId_returnsDTO() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));
        when(mapper.toAthleteDTO(athlete)).thenReturn(athleteDTO);

        AthleteDTO result = athleteService.findById(1L);

        assertNotNull(result);
        assertEquals("Ivan Ivanov", result.getName());
    }

    @Test
    void findById_nonExistingId_throwsResourceNotFoundException() {
        when(athleteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> athleteService.findById(99L));
    }
    @Test
    void findByKeycloakId_existing_returnsDTO() {
        when(athleteRepository.findByKeycloakUserId("kc-001")).thenReturn(Optional.of(athlete));
        when(mapper.toAthleteDTO(athlete)).thenReturn(athleteDTO);

        assertNotNull(athleteService.findByKeycloakId("kc-001"));
    }

    @Test
    void findByKeycloakId_notFound_returnsNull() {
        when(athleteRepository.findByKeycloakUserId("unknown")).thenReturn(Optional.empty());

        assertNull(athleteService.findByKeycloakId("unknown"));
    }

    @Test
    void save_validDTO_savesAndReturns() {
        when(mapper.toAthlete(athleteDTO)).thenReturn(athlete);
        when(athleteRepository.save(athlete)).thenReturn(athlete);
        when(mapper.toAthleteDTO(athlete)).thenReturn(athleteDTO);

        AthleteDTO result = athleteService.save(athleteDTO);

        assertNotNull(result);
        verify(athleteRepository).save(athlete);
    }

    @Test
    void saveBasic_newUser_createsAthleteRecord() {
        when(athleteRepository.existsByKeycloakUserId("kc-new")).thenReturn(false);

        AthleteDTO dto = new AthleteDTO();
        dto.setKeycloakUserId("kc-new");
        dto.setName("New User");
        dto.setUserRole(UserRole.ATHLETE);

        athleteService.saveBasic(dto);

        verify(athleteRepository).save(argThat(a ->
                a.getKeycloakUserId().equals("kc-new") &&
                a.getUserRole() == UserRole.ATHLETE
        ));
    }

    @Test
    void saveBasic_existingUser_doesNotSaveAgain() {
        when(athleteRepository.existsByKeycloakUserId("kc-001")).thenReturn(true);

        AthleteDTO dto = new AthleteDTO();
        dto.setKeycloakUserId("kc-001");

        athleteService.saveBasic(dto);

        verify(athleteRepository, never()).save(any());
    }

    @Test
    void saveBasic_nullUserRole_defaultsToAthlete() {
        when(athleteRepository.existsByKeycloakUserId("kc-new")).thenReturn(false);

        AthleteDTO dto = new AthleteDTO();
        dto.setKeycloakUserId("kc-new");
        dto.setName("New User");
        dto.setUserRole(null);

        athleteService.saveBasic(dto);

        verify(athleteRepository).save(argThat(a -> a.getUserRole() == UserRole.ATHLETE));
    }

    @Test
    void update_asOwner_succeeds() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));
        when(athleteRepository.save(any())).thenReturn(athlete);
        when(mapper.toAthleteDTO(any())).thenReturn(athleteDTO);

        assertNotNull(athleteService.update(1L, athleteDTO, "kc-001", false));
    }

    @Test
    void update_asAdmin_succeeds() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));
        when(athleteRepository.save(any())).thenReturn(athlete);
        when(mapper.toAthleteDTO(any())).thenReturn(athleteDTO);

        assertNotNull(athleteService.update(1L, athleteDTO, "kc-admin", true));
    }

    @Test
    void update_asOtherUser_throwsAccessDeniedException() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));

        assertThrows(AccessDeniedException.class,
                () -> athleteService.update(1L, athleteDTO, "kc-other", false));
    }

    @Test
    void update_notFound_throwsResourceNotFoundException() {
        when(athleteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> athleteService.update(99L, athleteDTO, "kc-001", false));
    }

    @Test
    void update_updatesFieldsCorrectly() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));
        when(athleteRepository.save(any())).thenReturn(athlete);
        when(mapper.toAthleteDTO(any())).thenReturn(athleteDTO);

        AthleteDTO updateDTO = new AthleteDTO();
        updateDTO.setName("Updated Name");
        updateDTO.setCountry("Germany");
        updateDTO.setGender(Gender.MALE);
        updateDTO.setDateOfBirth(LocalDate.of(2000, 1, 1));

        athleteService.update(1L, updateDTO, "kc-001", false);

        verify(athleteRepository).save(argThat(a ->
                a.getName().equals("Updated Name") &&
                a.getCountry().equals("Germany")
        ));
    }

    // ===== delete =====

    @Test
    void delete_asOwner_deletesAthlete() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));

        athleteService.delete(1L, "kc-001", false);

        verify(athleteRepository).delete(athlete);
    }

    @Test
    void delete_asAdmin_deletesAthlete() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));

        athleteService.delete(1L, "kc-admin", true);

        verify(athleteRepository).delete(athlete);
    }

    @Test
    void delete_asOtherUser_throwsAccessDeniedException() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(athlete));

        assertThrows(AccessDeniedException.class,
                () -> athleteService.delete(1L, "kc-other", false));
    }

    @Test
    void delete_notFound_throwsResourceNotFoundException() {
        when(athleteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> athleteService.delete(99L, "kc-001", false));
    }
}
