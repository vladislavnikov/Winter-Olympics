package com.olympics.service;

import com.olympics.dto.CompetitionDTO;
import com.olympics.entity.*;
import com.olympics.exception.BusinessException;
import com.olympics.exception.ResourceNotFoundException;
import com.olympics.mapper.OlympicsMapper;
import com.olympics.repository.CompetitionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompetitionServiceTest {

    @Mock private CompetitionRepository competitionRepository;
    @Mock private OlympicsMapper mapper;
    @InjectMocks private CompetitionService competitionService;

    private Competition slalom;
    private Competition biathlon;
    private CompetitionDTO slalomDTO;
    private CompetitionDTO biathlonDTO;

    @BeforeEach
    void setUp() {
        slalom = new Competition();
        slalom.setId(1L);
        slalom.setName("Men's Slalom");
        slalom.setType(CompetitionType.SKI_SLALOM);
        slalom.setGender(Gender.MALE);
        slalom.setMinAge(18);
        slalom.setQualifiersPerRun2(30);

        biathlon = new Competition();
        biathlon.setId(2L);
        biathlon.setName("Women's Biathlon");
        biathlon.setType(CompetitionType.BIATHLON);
        biathlon.setGender(Gender.FEMALE);
        biathlon.setMinAge(18);
        biathlon.setNumLaps(4);
        biathlon.setShootingStages(4);
        biathlon.setPenaltySeconds(60);

        slalomDTO = new CompetitionDTO();
        slalomDTO.setId(1L);
        slalomDTO.setName("Men's Slalom");
        slalomDTO.setType(CompetitionType.SKI_SLALOM);
        slalomDTO.setGender(Gender.MALE);
        slalomDTO.setMinAge(18);
        slalomDTO.setQualifiersPerRun2(30);

        biathlonDTO = new CompetitionDTO();
        biathlonDTO.setId(2L);
        biathlonDTO.setName("Women's Biathlon");
        biathlonDTO.setType(CompetitionType.BIATHLON);
        biathlonDTO.setGender(Gender.FEMALE);
        biathlonDTO.setMinAge(18);
        biathlonDTO.setNumLaps(4);
        biathlonDTO.setShootingStages(4);
        biathlonDTO.setPenaltySeconds(60);
    }

    @Test
    void findAll_returnsAllCompetitions() {
        when(competitionRepository.findAll()).thenReturn(List.of(slalom, biathlon));
        when(mapper.toCompetitionDTO(slalom)).thenReturn(slalomDTO);
        when(mapper.toCompetitionDTO(biathlon)).thenReturn(biathlonDTO);

        assertEquals(2, competitionService.findAll().size());
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        when(competitionRepository.findAll()).thenReturn(List.of());
        assertTrue(competitionService.findAll().isEmpty());
    }

    @Test
    void findById_existing_returnsDTO() {
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(slalom));
        when(mapper.toCompetitionDTO(slalom)).thenReturn(slalomDTO);

        CompetitionDTO result = competitionService.findById(1L);
        assertEquals("Men's Slalom", result.getName());
    }

    @Test
    void findById_notFound_throwsResourceNotFoundException() {
        when(competitionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> competitionService.findById(99L));
    }

    @Test
    void save_validSlalom_succeeds() {
        when(mapper.toCompetition(slalomDTO)).thenReturn(slalom);
        when(competitionRepository.save(slalom)).thenReturn(slalom);
        when(mapper.toCompetitionDTO(slalom)).thenReturn(slalomDTO);

        assertNotNull(competitionService.save(slalomDTO));
        verify(competitionRepository).save(slalom);
    }

    @Test
    void save_validBiathlon_succeeds() {
        when(mapper.toCompetition(biathlonDTO)).thenReturn(biathlon);
        when(competitionRepository.save(biathlon)).thenReturn(biathlon);
        when(mapper.toCompetitionDTO(biathlon)).thenReturn(biathlonDTO);

        assertNotNull(competitionService.save(biathlonDTO));
    }

    @Test
    void save_slalomWithoutQualifiers_throwsBusinessException() {
        slalomDTO.setQualifiersPerRun2(null);
        assertThrows(BusinessException.class, () -> competitionService.save(slalomDTO));
    }

    @Test
    void save_biathlonWithoutNumLaps_throwsBusinessException() {
        biathlonDTO.setNumLaps(null);
        assertThrows(BusinessException.class, () -> competitionService.save(biathlonDTO));
    }

    @Test
    void save_biathlonWithoutShootingStages_throwsBusinessException() {
        biathlonDTO.setShootingStages(null);
        assertThrows(BusinessException.class, () -> competitionService.save(biathlonDTO));
    }

    @Test
    void save_biathlonWithoutPenaltySeconds_throwsBusinessException() {
        biathlonDTO.setPenaltySeconds(null);
        assertThrows(BusinessException.class, () -> competitionService.save(biathlonDTO));
    }

    @Test
    void update_existingCompetition_succeeds() {
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(slalom));
        when(mapper.toCompetition(slalomDTO)).thenReturn(slalom);
        when(competitionRepository.save(any())).thenReturn(slalom);
        when(mapper.toCompetitionDTO(slalom)).thenReturn(slalomDTO);

        assertNotNull(competitionService.update(1L, slalomDTO));
    }

    @Test
    void update_setsIdCorrectly() {
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(slalom));
        when(mapper.toCompetition(slalomDTO)).thenReturn(slalom);
        when(competitionRepository.save(any())).thenReturn(slalom);
        when(mapper.toCompetitionDTO(slalom)).thenReturn(slalomDTO);

        competitionService.update(1L, slalomDTO);

        verify(competitionRepository).save(argThat(c -> c.getId().equals(1L)));
    }

    @Test
    void update_notFound_throwsResourceNotFoundException() {
        when(competitionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> competitionService.update(99L, slalomDTO));
    }

    @Test
    void delete_existing_deletesCompetition() {
        when(competitionRepository.existsById(1L)).thenReturn(true);

        competitionService.delete(1L);

        verify(competitionRepository).deleteById(1L);
    }

    @Test
    void delete_notFound_throwsResourceNotFoundException() {
        when(competitionRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> competitionService.delete(99L));
    }
}
