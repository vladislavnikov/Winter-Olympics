package com.olympics.service;

import com.olympics.dto.SkiSlalomResultDTO;
import com.olympics.entity.*;
import com.olympics.exception.BusinessException;
import com.olympics.exception.ResourceNotFoundException;
import com.olympics.mapper.OlympicsMapper;
import com.olympics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SkiSlalomService {

    private final SkiSlalomResultRepository resultRepository;
    private final AthleteRepository athleteRepository;
    private final CompetitionRepository competitionRepository;
    private final OlympicsMapper mapper;

    public List<SkiSlalomResultDTO> getResultsByCompetition(Long competitionId) {
        return resultRepository.findByCompetitionId(competitionId).stream()
                .map(mapper::toSlalomResultDTO)
                .collect(Collectors.toList());
    }

    public List<SkiSlalomResultDTO> getRun1Ranking(Long competitionId) {
        List<SkiSlalomResult> results = resultRepository.findRun1RankingByCompetitionId(competitionId);
        AtomicInteger rank = new AtomicInteger(1);
        return results.stream().map(r -> {
            SkiSlalomResultDTO dto = mapper.toSlalomResultDTO(r);
            dto.setRank(rank.getAndIncrement());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<SkiSlalomResultDTO> getFinalRanking(Long competitionId) {
        List<SkiSlalomResult> results = resultRepository.findFinalRankingByCompetitionId(competitionId);
        AtomicInteger rank = new AtomicInteger(1);
        return results.stream().map(r -> {
            SkiSlalomResultDTO dto = mapper.toSlalomResultDTO(r);
            dto.setRank(rank.getAndIncrement());
            return dto;
        }).collect(Collectors.toList());
    }

    public SkiSlalomResultDTO saveRun1Result(SkiSlalomResultDTO dto) {
        Athlete athlete = athleteRepository.findById(dto.getAthleteId())
                .orElseThrow(() -> new ResourceNotFoundException("Athlete", dto.getAthleteId()));
        Competition competition = competitionRepository.findById(dto.getCompetitionId())
                .orElseThrow(() -> new ResourceNotFoundException("Competition", dto.getCompetitionId()));

        validateEligibility(athlete, competition);

        if (resultRepository.existsByAthleteIdAndCompetitionId(dto.getAthleteId(), dto.getCompetitionId())) {
            throw new BusinessException("Athlete already has a result for this competition");
        }

        SkiSlalomResult result = SkiSlalomResult.builder()
                .athlete(athlete)
                .competition(competition)
                .run1Time(dto.isDnfRun1() ? null : dto.getRun1Time())
                .dnfRun1(dto.isDnfRun1())
                .build();

        return mapper.toSlalomResultDTO(resultRepository.save(result));
    }

    public SkiSlalomResultDTO saveRun2Result(Long resultId, Double run2Time, boolean dnf) {
        SkiSlalomResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Result", resultId));

        if (result.isDnfRun1()) {
            throw new BusinessException("Athlete DNF in Run 1 - cannot enter Run 2");
        }

        Competition comp = result.getCompetition();
        List<SkiSlalomResult> run1Results = resultRepository.findRun1RankingByCompetitionId(comp.getId());
        int qualifiers = comp.getQualifiersPerRun2() != null ? comp.getQualifiersPerRun2() : 30;

        boolean qualified = run1Results.stream()
                .limit(qualifiers)
                .anyMatch(r -> r.getId().equals(resultId));

        if (!qualified) {
            throw new BusinessException("Athlete did not qualify for Run 2");
        }

        result.setRun2Time(dnf ? null : run2Time);
        result.setDnfRun2(dnf);
        return mapper.toSlalomResultDTO(resultRepository.save(result));
    }

    private void validateEligibility(Athlete athlete, Competition competition) {
        if (athlete.getGender() == null) {
            throw new BusinessException("Athlete must have gender set before entering a competition. Please update your profile first.");
        }
        if (athlete.getDateOfBirth() == null) {
            throw new BusinessException("Athlete must have date of birth set before entering a competition. Please update your profile first.");
        }
        if (!athlete.getGender().equals(competition.getGender())) {
            throw new BusinessException("Athlete gender does not match competition gender");
        }
        int age = Period.between(athlete.getDateOfBirth(), LocalDate.now()).getYears();
        if (age < competition.getMinAge()) {
            throw new BusinessException("Athlete is too young for this competition (min age: " + competition.getMinAge() + ")");
        }
    }
}
