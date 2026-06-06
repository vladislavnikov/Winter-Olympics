package com.olympics.service;

import com.olympics.dto.MedalTableDTO;
import com.olympics.dto.OlympicsStatsDTO;
import com.olympics.entity.*;
import com.olympics.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OlympicsStatsServiceTest {

    @Mock private AthleteRepository athleteRepository;
    @Mock private SkiSlalomResultRepository slalomResultRepository;
    @Mock private BiathlonResultRepository biathlonResultRepository;
    @Mock private CompetitionRepository competitionRepository;
    @InjectMocks private OlympicsStatsService statsService;

    private Athlete bulgarianAthlete;
    private Athlete germanAthlete;
    private Athlete greekAthlete;
    private Competition slalomComp;
    private Competition biathlonComp;

    @BeforeEach
    void setUp() {
        bulgarianAthlete = new Athlete();
        bulgarianAthlete.setId(1L);
        bulgarianAthlete.setName("Ivan Ivanov");
        bulgarianAthlete.setCountry("Bulgaria");
        bulgarianAthlete.setDateOfBirth(LocalDate.of(1990, 1, 1)); // oldest

        germanAthlete = new Athlete();
        germanAthlete.setId(2L);
        germanAthlete.setName("Hans Mueller");
        germanAthlete.setCountry("Germany");
        germanAthlete.setDateOfBirth(LocalDate.of(2000, 6, 15)); // youngest

        greekAthlete = new Athlete();
        greekAthlete.setId(3L);
        greekAthlete.setName("Nikos Papadopoulos");
        greekAthlete.setCountry("Greece");
        greekAthlete.setDateOfBirth(LocalDate.of(1995, 3, 20));

        slalomComp = new Competition();
        slalomComp.setId(1L);
        slalomComp.setType(CompetitionType.SKI_SLALOM);

        biathlonComp = new Competition();
        biathlonComp.setId(2L);
        biathlonComp.setType(CompetitionType.BIATHLON);
    }

    @Test
    void buildMedalTable_noCompetitions_returnsEmptyList() {
        when(competitionRepository.findAll()).thenReturn(List.of());

        assertTrue(statsService.buildMedalTable().isEmpty());
    }

    @Test
    void buildMedalTable_slalomTop3_assignsGoldSilverBronze() {
        SkiSlalomResult gold = slalomResult(bulgarianAthlete, 55.0, 58.0);
        SkiSlalomResult silver = slalomResult(germanAthlete, 56.0, 59.0);
        SkiSlalomResult bronze = slalomResult(greekAthlete, 57.0, 60.0);

        when(competitionRepository.findAll()).thenReturn(List.of(slalomComp));
        when(slalomResultRepository.findFinalRankingByCompetitionId(1L))
                .thenReturn(List.of(gold, silver, bronze));

        List<MedalTableDTO> table = statsService.buildMedalTable();

        assertEquals(3, table.size());
        MedalTableDTO bg = table.stream()
                .filter(m -> m.getCountry().equals("Bulgaria")).findFirst().orElseThrow();
        assertEquals(1, bg.getGold());
        assertEquals(0, bg.getSilver());
        assertEquals(0, bg.getBronze());
        assertEquals(1, bg.getTotal());
    }

    @Test
    void buildMedalTable_twoCompetitions_accumulatesMedals() {
        Athlete bulgarianAthlete2 = new Athlete();
        bulgarianAthlete2.setId(4L);
        bulgarianAthlete2.setName("Georgi Petrov");
        bulgarianAthlete2.setCountry("Bulgaria");
        bulgarianAthlete2.setDateOfBirth(LocalDate.of(1998, 5, 5));

        SkiSlalomResult sGold = slalomResult(bulgarianAthlete, 55.0, 58.0);
        SkiSlalomResult sSilver = slalomResult(germanAthlete, 56.0, 59.0);

        BiathlonResult bGold = biathlonResult(bulgarianAthlete2, 1800.0, 0, false);
        BiathlonResult bSilver = biathlonResult(greekAthlete, 1850.0, 1, false);

        when(competitionRepository.findAll()).thenReturn(List.of(slalomComp, biathlonComp));
        when(slalomResultRepository.findFinalRankingByCompetitionId(1L))
                .thenReturn(List.of(sGold, sSilver));
        when(biathlonResultRepository.findFinalRankingByCompetitionId(2L))
                .thenReturn(List.of(bGold, bSilver));

        List<MedalTableDTO> table = statsService.buildMedalTable();

        long bulgariaTotal = table.stream()
                .filter(m -> m.getCountry().equals("Bulgaria"))
                .mapToLong(MedalTableDTO::getTotal).sum();
        assertEquals(2, bulgariaTotal); // gold in slalom + gold in biathlon
    }

    @Test
    void buildMedalTable_fewerThan3Athletes_handlesGracefully() {
        SkiSlalomResult gold = slalomResult(bulgarianAthlete, 55.0, 58.0);
        SkiSlalomResult silver = slalomResult(germanAthlete, 56.0, 59.0);

        when(competitionRepository.findAll()).thenReturn(List.of(slalomComp));
        when(slalomResultRepository.findFinalRankingByCompetitionId(1L))
                .thenReturn(List.of(gold, silver));

        List<MedalTableDTO> table = statsService.buildMedalTable();

        assertEquals(2, table.size()); // only 2 countries
    }

    @Test
    void getStats_noAthletes_returnsZeroAndNA() {
        when(athleteRepository.findAll()).thenReturn(List.of());
        when(competitionRepository.findAll()).thenReturn(List.of());

        OlympicsStatsDTO stats = statsService.getStats();

        assertEquals(0.0, stats.getAverageAge());
        assertEquals("N/A", stats.getYoungestMedalistName());
        assertEquals("N/A", stats.getOldestMedalistName());
    }

    @Test
    void getStats_athleteWithNullDob_skippedInAverage() {
        Athlete noDob = new Athlete();
        noDob.setId(99L);
        noDob.setName("No DOB");
        noDob.setDateOfBirth(null);

        when(athleteRepository.findAll()).thenReturn(List.of(bulgarianAthlete, noDob));
        when(competitionRepository.findAll()).thenReturn(List.of());

        OlympicsStatsDTO stats = statsService.getStats();

        assertTrue(stats.getAverageAge() > 0);
    }

    @Test
    void getStats_withMedalists_returnsYoungestAndOldest() {
        SkiSlalomResult gold = slalomResult(bulgarianAthlete, 55.0, 58.0); // born 1990 = oldest
        SkiSlalomResult silver = slalomResult(germanAthlete, 56.0, 59.0);  // born 2000 = youngest

        when(athleteRepository.findAll()).thenReturn(List.of(bulgarianAthlete, germanAthlete));
        when(competitionRepository.findAll()).thenReturn(List.of(slalomComp));
        when(slalomResultRepository.findFinalRankingByCompetitionId(1L))
                .thenReturn(List.of(gold, silver));

        OlympicsStatsDTO stats = statsService.getStats();

        assertEquals("Hans Mueller", stats.getYoungestMedalistName());
        assertEquals("Ivan Ivanov", stats.getOldestMedalistName());
    }

    @Test
    void getStats_averageAge_calculatedCorrectly() {
        // bulgarianAthlete born 1990 (~35 years), germanAthlete born 2000 (~25 years) → avg ~30
        when(athleteRepository.findAll()).thenReturn(List.of(bulgarianAthlete, germanAthlete));
        when(competitionRepository.findAll()).thenReturn(List.of());

        OlympicsStatsDTO stats = statsService.getStats();

        assertTrue(stats.getAverageAge() > 25 && stats.getAverageAge() < 40);
    }

    private SkiSlalomResult slalomResult(Athlete athlete, double r1, double r2) {
        SkiSlalomResult r = new SkiSlalomResult();
        r.setAthlete(athlete);
        r.setCompetition(slalomComp);
        r.setRun1Time(r1);
        r.setRun2Time(r2);
        r.setDnfRun1(false);
        r.setDnfRun2(false);
        return r;
    }

    private BiathlonResult biathlonResult(Athlete athlete, double skiTime,
                                           int misses, boolean dnf) {
        BiathlonResult r = new BiathlonResult();
        r.setAthlete(athlete);
        r.setCompetition(biathlonComp);
        r.setSkiTime(skiTime);
        r.setMissedShots(misses);
        r.setDnf(dnf);
        return r;
    }
}
