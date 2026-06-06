package com.olympics.service;

import com.olympics.dto.BiathlonResultDTO;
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
class BiathlonServiceTest {

    @Mock private BiathlonResultRepository resultRepository;
    @Mock private AthleteRepository athleteRepository;
    @Mock private CompetitionRepository competitionRepository;
    @Mock private OlympicsMapper mapper;
    @InjectMocks private BiathlonService biathlonService;

    private Athlete femaleAthlete;
    private Athlete maleAthlete;
    private Athlete youngAthlete;
    private Competition femaleComp;
    private BiathlonResultDTO dto;

    @BeforeEach
    void setUp() {
        femaleAthlete = new Athlete();
        femaleAthlete.setId(1L);
        femaleAthlete.setName("Elena Dimitrova");
        femaleAthlete.setGender(Gender.FEMALE);
        femaleAthlete.setDateOfBirth(LocalDate.of(1997, 12, 15));

        maleAthlete = new Athlete();
        maleAthlete.setId(2L);
        maleAthlete.setName("Petar Petrov");
        maleAthlete.setGender(Gender.MALE);
        maleAthlete.setDateOfBirth(LocalDate.of(2000, 3, 15));

        youngAthlete = new Athlete();
        youngAthlete.setId(3L);
        youngAthlete.setName("Young One");
        youngAthlete.setGender(Gender.FEMALE);
        youngAthlete.setDateOfBirth(LocalDate.now().minusYears(12));

        femaleComp = new Competition();
        femaleComp.setId(1L);
        femaleComp.setName("Women's Biathlon");
        femaleComp.setType(CompetitionType.BIATHLON);
        femaleComp.setGender(Gender.FEMALE);
        femaleComp.setMinAge(18);
        femaleComp.setShootingStages(4);
        femaleComp.setPenaltySeconds(60);

        dto = new BiathlonResultDTO();
        dto.setAthleteId(1L);
        dto.setCompetitionId(1L);
        dto.setSkiTime(1800.0);
        dto.setMissedShots(2);
        dto.setDnf(false);
    }

    @Test
    void saveResult_validAthlete_succeeds() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(false);
        BiathlonResult saved = buildResult(femaleAthlete, femaleComp, 1800.0, 2, false);
        when(resultRepository.save(any())).thenReturn(saved);
        when(mapper.toBiathlonResultDTO(saved)).thenReturn(new BiathlonResultDTO());

        assertNotNull(biathlonService.saveResult(dto));
        verify(resultRepository).save(any(BiathlonResult.class));
    }

    @Test
    void saveResult_dnfAthlete_savesNullSkiTime() {
        dto.setDnf(true);
        dto.setSkiTime(null);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(false);
        BiathlonResult saved = buildResult(femaleAthlete, femaleComp, null, 0, true);
        when(resultRepository.save(any())).thenReturn(saved);
        when(mapper.toBiathlonResultDTO(any())).thenReturn(new BiathlonResultDTO());

        biathlonService.saveResult(dto);

        verify(resultRepository).save(argThat(r -> r.isDnf() && r.getSkiTime() == null));
    }

    @Test
    void saveResult_wrongGender_throwsBusinessException() {
        dto.setAthleteId(2L);
        when(athleteRepository.findById(2L)).thenReturn(Optional.of(maleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));

        assertThrows(BusinessException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_tooYoung_throwsBusinessException() {
        dto.setAthleteId(3L);
        when(athleteRepository.findById(3L)).thenReturn(Optional.of(youngAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));

        assertThrows(BusinessException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_nullGender_throwsBusinessException() {
        femaleAthlete.setGender(null);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));

        assertThrows(BusinessException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_nullDateOfBirth_throwsBusinessException() {
        femaleAthlete.setDateOfBirth(null);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));

        assertThrows(BusinessException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_duplicateEntry_throwsBusinessException() {
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_tooManyMissedShots_throwsBusinessException() {
        dto.setMissedShots(25); // max = 4 stages * 5 = 20
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_zeroMissedShots_succeeds() {
        dto.setMissedShots(0);
        when(athleteRepository.findById(1L)).thenReturn(Optional.of(femaleAthlete));
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(femaleComp));
        when(resultRepository.existsByAthleteIdAndCompetitionId(1L, 1L)).thenReturn(false);
        BiathlonResult saved = buildResult(femaleAthlete, femaleComp, 1800.0, 0, false);
        when(resultRepository.save(any())).thenReturn(saved);
        when(mapper.toBiathlonResultDTO(any())).thenReturn(new BiathlonResultDTO());

        assertDoesNotThrow(() -> biathlonService.saveResult(dto));
    }

    @Test
    void saveResult_athleteNotFound_throwsResourceNotFoundException() {
        dto.setAthleteId(99L);
        when(athleteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> biathlonService.saveResult(dto));
    }

    @Test
    void getFinalRanking_assignsRanksCorrectly() {
        BiathlonResult r1 = buildResult(femaleAthlete, femaleComp, 1800.0, 0, false);
        BiathlonResult r2 = buildResult(maleAthlete, femaleComp, 1900.0, 1, false);

        when(resultRepository.findFinalRankingByCompetitionId(1L)).thenReturn(List.of(r1, r2));
        BiathlonResultDTO dto1 = new BiathlonResultDTO();
        BiathlonResultDTO dto2 = new BiathlonResultDTO();
        when(mapper.toBiathlonResultDTO(r1)).thenReturn(dto1);
        when(mapper.toBiathlonResultDTO(r2)).thenReturn(dto2);

        List<BiathlonResultDTO> ranking = biathlonService.getFinalRanking(1L);

        assertEquals(2, ranking.size());
        assertEquals(1, ranking.get(0).getRank());
        assertEquals(2, ranking.get(1).getRank());
    }

    @Test
    void getPenaltyTime_2misses_returns120() {
        BiathlonResult result = new BiathlonResult();
        result.setMissedShots(2);
        result.setCompetition(femaleComp); // penaltySeconds = 60

        assertEquals(120.0, result.getPenaltyTime());
    }

    @Test
    void getPenaltyTime_0misses_returns0() {
        BiathlonResult result = new BiathlonResult();
        result.setMissedShots(0);
        result.setCompetition(femaleComp);

        assertEquals(0.0, result.getPenaltyTime());
    }

    @Test
    void getTotalTime_skiTimePlusPenalty_returnsCorrectSum() {
        BiathlonResult result = buildResult(femaleAthlete, femaleComp, 1800.0, 3, false);
        // 1800 + (3 * 60) = 1980

        assertEquals(1980.0, result.getTotalTime());
    }

    @Test
    void getTotalTime_noPenalty_returnsSkiTime() {
        BiathlonResult result = buildResult(femaleAthlete, femaleComp, 1800.0, 0, false);

        assertEquals(1800.0, result.getTotalTime());
    }

    @Test
    void getTotalTime_dnf_returnsNull() {
        BiathlonResult result = buildResult(femaleAthlete, femaleComp, 1800.0, 0, true);

        assertNull(result.getTotalTime());
    }

    @Test
    void getTotalTime_nullSkiTime_returnsNull() {
        BiathlonResult result = buildResult(femaleAthlete, femaleComp, null, 0, false);

        assertNull(result.getTotalTime());
    }

    private BiathlonResult buildResult(Athlete athlete, Competition comp,
                                       Double skiTime, int misses, boolean dnf) {
        BiathlonResult r = new BiathlonResult();
        r.setAthlete(athlete);
        r.setCompetition(comp);
        r.setSkiTime(skiTime);
        r.setMissedShots(misses);
        r.setDnf(dnf);
        return r;
    }
}
