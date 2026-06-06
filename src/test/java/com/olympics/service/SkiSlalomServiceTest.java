package com.olympics.service;

import com.olympics.dto.SkiSlalomResultDTO;
import com.olympics.entity.*;
import com.olympics.exception.BusinessException;
import com.olympics.exception.ResourceNotFoundException;
import com.olympics.mapper.OlympicsMapper;
import com.olympics.repository.*;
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
class SkiSlalomServiceTest {

    @Mock private SkiSlalomResultRepository resultRepository;
    @Mock private AthleteRepository athleteRepository;
    @Mock private CompetitionRepository competitionRepository;
    @Mock private OlympicsMapper mapper;
    @InjectMocks private SkiSlalomService skiSlalomService;

    private Athlete maleAthlete;
    private Athlete femaleAthlete;
    private Athlete youngAthlete;
    private Athlete noProfileAthlete;
    private Competition maleComp;
    private SkiSlalomResultDTO dto;

    @BeforeEach
    void setUp() {
        maleAthlete = new Athlete();
        maleAthlete.setId(1L);
        maleAthlete.setName("Petar Petrov");
        maleAthlete.setGender(Gender.MALE);
        maleAthlete.setDateOfBirth(LocalDate.of(2000, 3, 15));

        femaleAthlete = new Athlete();
        femaleAthlete.setId(2L);
        femaleAthlete.setName("Maria Ivanova");
        femaleAthlete.setGender(Gender.FEMALE);
        femaleAthlete.setDateOfBirth(LocalDate.of(2002, 10, 1));

        youngAthlete = new Athlete();
        youngAthlete.setId(3L);
        youngAthlete.setName("Young One");
        youngAthlete.setGender(Gender.MALE);
        youngAthlete.setDateOfBirth(LocalDate.now().minusYears(10));

        noProfileAthlete = new Athlete();
        noProfileAthlete.setId(4L);
        noProfileAthlete.setName("Incomplete Profile");
        noProfileAthlete.setGender(null);
        noProfileAthlete.setDateOfBirth(null);

        maleComp = new Competition();
        maleComp.setId(1L);
        maleComp.setName("Men's Slalom");
        maleComp.setType(CompetitionType.SKI_SLALOM);
        maleComp.setGender(Gender.MALE);
        maleComp.setMinAge(18);
        maleComp.setQualifiersPerRun2(30);

        dto = new SkiSlalomResultDTO();
        dto.setAthleteId(1L);
        dto.setCompetitionId(1L);
        dto.setRun1Time(58.234);
        dto.setDnfRun1(false);
    }

    @Test
    void saveRun1_validAthlete_succeeds() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(maleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(false);
        SkiSlalomResult saved = buildResult(maleAthlete, maleComp, 58.234, false);
        when(resultRepository.save(any())).thenReturn(saved);
        when(mapper.toSlalomResultDTO(saved)).thenReturn(new SkiSlalomResultDTO());

        assertNotNull(skiSlalomService.saveRun1Result(dto));
        verify(resultRepository).save(any(SkiSlalomResult.class));
    }

    @Test
    void saveRun1_dnfAthlete_savesNullTime() {
        dto.setDnfRun1(true);
        dto.setRun1Time(null);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(maleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(false);
        SkiSlalomResult saved = buildResult(maleAthlete, maleComp, null, true);
        when(resultRepository.save(any())).thenReturn(saved);
        when(mapper.toSlalomResultDTO(any())).thenReturn(new SkiSlalomResultDTO());

        skiSlalomService.saveRun1Result(dto);

        verify(resultRepository).save(argThat(r -> r.isDnfRun1() && r.getRun1Time() == null));
    }

    @Test
    void saveRun1_wrongGender_throwsBusinessException() {
        dto.setAthleteId(2L);
        when(athleteRepository.findById(2L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun1_tooYoung_throwsBusinessException() {
        dto.setAthleteId(3L);
        when(athleteRepository.findById(3L)).thenReturn(Optional.of(youngAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun1_nullGender_throwsBusinessException() {
        dto.setAthleteId(4L);
        when(athleteRepository.findById(4L)).thenReturn(Optional.of(noProfileAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun1_nullDateOfBirth_throwsBusinessException() {
        maleAthlete.setDateOfBirth(null);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(maleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun1_duplicateEntry_throwsBusinessException() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(maleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(maleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun1_athleteNotFound_throwsResourceNotFoundException() {
        dto.setAthleteId(99L);
        when(athleteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun1_competitionNotFound_throwsResourceNotFoundException() {
        dto.setCompetitionId(99L);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(maleAthlete));
        when(competitionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> skiSlalomService.saveRun1Result(dto));
    }

    @Test
    void saveRun2_qualifiedAthlete_succeeds() {
        SkiSlalomResult existing = buildResult(maleAthlete, maleComp, 58.234, false);
        existing.setId(1L);

        when(resultRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(resultRepository.findRun1RankingByCompetitionId(1L)).thenReturn(List.of(existing));
        when(resultRepository.save(any())).thenReturn(existing);
        when(mapper.toSlalomResultDTO(any())).thenReturn(new SkiSlalomResultDTO());

        assertDoesNotThrow(() -> skiSlalomService.saveRun2Result(1L, 60.0, false));
        verify(resultRepository).save(argThat(r -> r.getRun2Time() == 60.0));
    }

    @Test
    void saveRun2_dnfRun2_savesNullTime() {
        SkiSlalomResult existing = buildResult(maleAthlete, maleComp, 58.234, false);
        existing.setId(1L);

        when(resultRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(resultRepository.findRun1RankingByCompetitionId(1L)).thenReturn(List.of(existing));
        when(resultRepository.save(any())).thenReturn(existing);
        when(mapper.toSlalomResultDTO(any())).thenReturn(new SkiSlalomResultDTO());

        skiSlalomService.saveRun2Result(1L, null, true);

        verify(resultRepository).save(argThat(r -> r.isDnfRun2() && r.getRun2Time() == null));
    }

    @Test
    void saveRun2_dnfRun1Athlete_throwsBusinessException() {
        SkiSlalomResult dnfResult = buildResult(maleAthlete, maleComp, null, true);
        dnfResult.setId(1L);

        when(resultRepository.findById(1L)).thenReturn(Optional.of(dnfResult));

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun2Result(1L, 60.0, false));
    }

    @Test
    void saveRun2_notQualified_throwsBusinessException() {
        maleComp.setQualifiersPerRun2(0);
        SkiSlalomResult existing = buildResult(maleAthlete, maleComp, 58.234, false);
        existing.setId(1L);

        when(resultRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(resultRepository.findRun1RankingByCompetitionId(1L)).thenReturn(List.of(existing));

        assertThrows(BusinessException.class, () -> skiSlalomService.saveRun2Result(1L, 60.0, false));
    }

    @Test
    void saveRun2_resultNotFound_throwsResourceNotFoundException() {
        when(resultRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> skiSlalomService.saveRun2Result(99L, 60.0, false));
    }

    @Test
    void getRun1Ranking_assignsRanksCorrectly() {
        SkiSlalomResult r1 = buildResult(maleAthlete, maleComp, 55.0, false);
        SkiSlalomResult r2 = buildResult(femaleAthlete, maleComp, 57.0, false);

        when(resultRepository.findRun1RankingByCompetitionId(1L)).thenReturn(List.of(r1, r2));
        SkiSlalomResultDTO dto1 = new SkiSlalomResultDTO();
        SkiSlalomResultDTO dto2 = new SkiSlalomResultDTO();
        when(mapper.toSlalomResultDTO(r1)).thenReturn(dto1);
        when(mapper.toSlalomResultDTO(r2)).thenReturn(dto2);

        List<SkiSlalomResultDTO> ranking = skiSlalomService.getRun1Ranking(1L);

        assertEquals(2, ranking.size());
        assertEquals(1, ranking.get(0).getRank());
        assertEquals(2, ranking.get(1).getRank());
    }

    @Test
    void getTotalTime_bothRunsFinished_returnsSum() {
        SkiSlalomResult result = new SkiSlalomResult();
        result.setRun1Time(58.234);
        result.setRun2Time(60.123);

        assertEquals(118.357, result.getTotalTime());
    }

    @Test
    void getTotalTime_dnfRun1_returnsNull() {
        SkiSlalomResult result = new SkiSlalomResult();
        result.setDnfRun1(true);
        result.setRun2Time(60.0);

        assertNull(result.getTotalTime());
    }

    @Test
    void getTotalTime_dnfRun2_returnsNull() {
        SkiSlalomResult result = new SkiSlalomResult();
        result.setRun1Time(58.234);
        result.setDnfRun2(true);

        assertNull(result.getTotalTime());
    }

    @Test
    void getTotalTime_noRun2_returnsNull() {
        SkiSlalomResult result = new SkiSlalomResult();
        result.setRun1Time(58.234);
        result.setRun2Time(null);

        assertNull(result.getTotalTime());
    }

    private SkiSlalomResult buildResult(Athlete athlete, Competition comp,
                                        Double run1Time, boolean dnf) {
        SkiSlalomResult r = new SkiSlalomResult();
        r.setAthlete(athlete);
        r.setCompetition(comp);
        r.setRun1Time(run1Time);
        r.setDnfRun1(dnf);
        return r;
    }
}
