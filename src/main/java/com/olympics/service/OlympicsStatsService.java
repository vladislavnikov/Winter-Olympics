package com.olympics.service;

import com.olympics.dto.MedalTableDTO;
import com.olympics.dto.OlympicsStatsDTO;
import com.olympics.entity.*;
import com.olympics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OlympicsStatsService {

    private final AthleteRepository athleteRepository;
    private final SkiSlalomResultRepository slalomResultRepository;
    private final BiathlonResultRepository biathlonResultRepository;
    private final CompetitionRepository competitionRepository;

    public OlympicsStatsDTO getStats() {
        List<Athlete> allAthletes = athleteRepository.findAll();

        double avgAge = allAthletes.stream()
                .filter(a -> a.getDateOfBirth() != null)
                .mapToInt(a -> Period.between(a.getDateOfBirth(), LocalDate.now()).getYears())
                .average()
                .orElse(0.0);

        List<Athlete> medalists = getMedalists();

        Athlete youngest = medalists.stream()
                .filter(a -> a.getDateOfBirth() != null)
                .max(Comparator.comparing(Athlete::getDateOfBirth))
                .orElse(null);

        Athlete oldest = medalists.stream()
                .filter(a -> a.getDateOfBirth() != null)
                .min(Comparator.comparing(Athlete::getDateOfBirth))
                .orElse(null);

        return OlympicsStatsDTO.builder()
                .averageAge(Math.round(avgAge * 100.0) / 100.0)
                .youngestMedalistName(youngest != null ? youngest.getName() : "N/A")
                .oldestMedalistName(oldest != null ? oldest.getName() : "N/A")
                .medalTable(buildMedalTable())
                .build();
    }

    public List<MedalTableDTO> buildMedalTable() {
        Map<String, long[]> medalMap = new HashMap<>();

        List<Competition> competitions = competitionRepository.findAll();
        for (Competition comp : competitions) {
            List<Athlete> top3 = getTop3ForCompetition(comp);
            for (int i = 0; i < top3.size(); i++) {
                String country = top3.get(i).getCountry();
                medalMap.putIfAbsent(country, new long[3]);
                medalMap.get(country)[i]++;
            }
        }

        return medalMap.entrySet().stream()
                .map(e -> MedalTableDTO.builder()
                        .country(e.getKey())
                        .gold(e.getValue()[0])
                        .silver(e.getValue()[1])
                        .bronze(e.getValue()[2])
                        .total(e.getValue()[0] + e.getValue()[1] + e.getValue()[2])
                        .build())
                .sorted(Comparator.comparingLong(MedalTableDTO::getGold).reversed()
                        .thenComparingLong(MedalTableDTO::getSilver).reversed()
                        .thenComparingLong(MedalTableDTO::getBronze).reversed())
                .collect(Collectors.toList());
    }

    private List<Athlete> getTop3ForCompetition(Competition comp) {
        if (comp.getType() == CompetitionType.SKI_SLALOM) {
            return slalomResultRepository.findFinalRankingByCompetitionId(comp.getId())
                    .stream().limit(3).map(SkiSlalomResult::getAthlete).collect(Collectors.toList());
        } else {
            return biathlonResultRepository.findFinalRankingByCompetitionId(comp.getId())
                    .stream().limit(3).map(BiathlonResult::getAthlete).collect(Collectors.toList());
        }
    }

    private List<Athlete> getMedalists() {
        return competitionRepository.findAll().stream()
                .flatMap(comp -> getTop3ForCompetition(comp).stream())
                .distinct()
                .collect(Collectors.toList());
    }
}