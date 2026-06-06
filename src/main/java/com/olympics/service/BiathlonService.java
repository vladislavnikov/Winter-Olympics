package com.olympics.service;

import com.olympics.dto.BiathlonResultDTO;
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
public class BiathlonService {

    private final BiathlonResultRepository resultRepository;
    private final AthleteRepository athleteRepository;
    private final CompetitionRepository competitionRepository;
    private final OlympicsMapper mapper;

    public List<BiathlonResultDTO> getFinalRanking(Long competitionId) {
        List<BiathlonResult> results = resultRepository.findFinalRankingByCompetitionId(competitionId);
        AtomicInteger rank = new AtomicInteger(1);
        return results.stream().map(r -> {
            BiathlonResultDTO dto = mapper.toBiathlonResultDTO(r);
            dto.setRank(rank.getAndIncrement());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<BiathlonResultDTO> getResultsByCompetition(Long competitionId) {
        return resultRepository.findByCompetitionId(competitionId).stream()
                .map(mapper::toBiathlonResultDTO)
                .collect(Collectors.toList());
    }

    public BiathlonResultDTO saveResult(BiathlonResultDTO dto) {
        Athlete athlete = athleteRepository.findById(dto.getAthleteId())
                .orElseThrow(() -> new ResourceNotFoundException("Athlete", dto.getAthleteId()));
        Competition competition = competitionRepository.findById(dto.getCompetitionId())
                .orElseThrow(() -> new ResourceNotFoundException("Competition", dto.getCompetitionId()));

        validateEligibility(athlete, competition);

        if (resultRepository.existsByAthleteIdAndCompetitionId(dto.getAthleteId(), dto.getCompetitionId())) {
            throw new BusinessException("Athlete already has a result for this competition");
        }

        if (dto.getMissedShots() != null && competition.getShootingStages() != null) {
            int maxMisses = competition.getShootingStages() * 5;
            if (dto.getMissedShots() > maxMisses) {
                throw new BusinessException("Missed shots exceed maximum possible (" + maxMisses + ")");
            }
        }

        BiathlonResult result = BiathlonResult.builder()
                .athlete(athlete)
                .competition(competition)
                .skiTime(dto.isDnf() ? null : dto.getSkiTime())
                .missedShots(dto.getMissedShots() != null ? dto.getMissedShots() : 0)
                .dnf(dto.isDnf())
                .build();

        return mapper.toBiathlonResultDTO(resultRepository.save(result));
    }

    private void validateEligibility(Athlete athlete, Competition competition) {
        if (athlete.getGender() == null) {
            throw new BusinessException("Athlete must have gender set before entering a competition.");
        }
        if (athlete.getDateOfBirth() == null) {
            throw new BusinessException("Athlete must have date of birth set before entering a competition.");
        }
        if (!athlete.getGender().equals(competition.getGender())) {
            throw new BusinessException("Athlete gender does not match competition gender");
        }
        int age = Period.between(athlete.getDateOfBirth(), LocalDate.now()).getYears();
        if (age < competition.getMinAge()) {
            throw new BusinessException("Athlete is too young (min age: " + competition.getMinAge() + ")");
        }
    }
}
