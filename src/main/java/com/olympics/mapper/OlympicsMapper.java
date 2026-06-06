package com.olympics.mapper;

import com.olympics.dto.*;
import com.olympics.entity.*;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class OlympicsMapper {

    private final ModelMapper modelMapper;

    public OlympicsMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public AthleteDTO toAthleteDTO(Athlete athlete) {
        AthleteDTO dto = modelMapper.map(athlete, AthleteDTO.class);
        dto.setUserRole(athlete.getUserRole());
        return dto;
    }

    public Athlete toAthlete(AthleteDTO dto) {
        return modelMapper.map(dto, Athlete.class);
    }

    public CompetitionDTO toCompetitionDTO(Competition competition) {
        return modelMapper.map(competition, CompetitionDTO.class);
    }

    public Competition toCompetition(CompetitionDTO dto) {
        return modelMapper.map(dto, Competition.class);
    }

    public SkiSlalomResultDTO toSlalomResultDTO(SkiSlalomResult result) {
        SkiSlalomResultDTO dto = modelMapper.map(result, SkiSlalomResultDTO.class);
        dto.setAthleteId(result.getAthlete().getId());
        dto.setAthleteName(result.getAthlete().getName());
        dto.setCompetitionId(result.getCompetition().getId());
        dto.setTotalTime(result.getTotalTime());
        return dto;
    }

    public BiathlonResultDTO toBiathlonResultDTO(BiathlonResult result) {
        BiathlonResultDTO dto = modelMapper.map(result, BiathlonResultDTO.class);
        dto.setAthleteId(result.getAthlete().getId());
        dto.setAthleteName(result.getAthlete().getName());
        dto.setCompetitionId(result.getCompetition().getId());
        dto.setPenaltyTime(result.getPenaltyTime());
        dto.setTotalTime(result.getTotalTime());
        return dto;
    }
}
