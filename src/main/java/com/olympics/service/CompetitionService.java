package com.olympics.service;

import com.olympics.dto.CompetitionDTO;
import com.olympics.entity.*;
import com.olympics.exception.BusinessException;
import com.olympics.exception.ResourceNotFoundException;
import com.olympics.mapper.OlympicsMapper;
import com.olympics.repository.CompetitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CompetitionService {

    private final CompetitionRepository competitionRepository;
    private final OlympicsMapper mapper;

    public List<CompetitionDTO> findAll() {
        return competitionRepository.findAll().stream()
                .map(mapper::toCompetitionDTO)
                .collect(Collectors.toList());
    }

    public CompetitionDTO findById(Long id) {
        return competitionRepository.findById(id)
                .map(mapper::toCompetitionDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Competition", id));
    }

    public CompetitionDTO save(CompetitionDTO dto) {
        validateCompetitionDTO(dto);
        Competition competition = mapper.toCompetition(dto);
        return mapper.toCompetitionDTO(competitionRepository.save(competition));
    }

    public CompetitionDTO update(Long id, CompetitionDTO dto) {
        competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition", id));
        validateCompetitionDTO(dto);
        Competition competition = mapper.toCompetition(dto);
        competition.setId(id);
        return mapper.toCompetitionDTO(competitionRepository.save(competition));
    }

    public void delete(Long id) {
        if (!competitionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Competition", id);
        }
        competitionRepository.deleteById(id);
    }

    private void validateCompetitionDTO(CompetitionDTO dto) {
        if (dto.getType() == CompetitionType.BIATHLON) {
            if (dto.getNumLaps() == null || dto.getShootingStages() == null || dto.getPenaltySeconds() == null) {
                throw new BusinessException("Biathlon requires numLaps, shootingStages, and penaltySeconds");
            }
        }
        if (dto.getType() == CompetitionType.SKI_SLALOM) {
            if (dto.getQualifiersPerRun2() == null) {
                throw new BusinessException("Ski Slalom requires qualifiersPerRun2");
            }
        }
    }
}
