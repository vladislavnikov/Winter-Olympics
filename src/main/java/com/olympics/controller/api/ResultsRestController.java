package com.olympics.controller.api;

import com.olympics.dto.*;
import com.olympics.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResultsRestController {

    private final SkiSlalomService slalomService;
    private final BiathlonService biathlonService;
    private final OlympicsStatsService statsService;

    // Slalom endpoints
    @GetMapping("/slalom/{competitionId}/results")
    public List<SkiSlalomResultDTO> getSlalomResults(@PathVariable Long competitionId) {
        return slalomService.getResultsByCompetition(competitionId);
    }

    @GetMapping("/slalom/{competitionId}/ranking/run1")
    public List<SkiSlalomResultDTO> getSlalomRun1Ranking(@PathVariable Long competitionId) {
        return slalomService.getRun1Ranking(competitionId);
    }

    @GetMapping("/slalom/{competitionId}/ranking/final")
    public List<SkiSlalomResultDTO> getSlalomFinalRanking(@PathVariable Long competitionId) {
        return slalomService.getFinalRanking(competitionId);
    }

    @PostMapping("/slalom/{competitionId}/run1")
    public ResponseEntity<SkiSlalomResultDTO> addSlalomRun1(
            @PathVariable Long competitionId, @RequestBody SkiSlalomResultDTO dto) {
        dto.setCompetitionId(competitionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(slalomService.saveRun1Result(dto));
    }

    // Biathlon endpoints
    @GetMapping("/biathlon/{competitionId}/results")
    public List<BiathlonResultDTO> getBiathlonResults(@PathVariable Long competitionId) {
        return biathlonService.getResultsByCompetition(competitionId);
    }

    @GetMapping("/biathlon/{competitionId}/ranking")
    public List<BiathlonResultDTO> getBiathlonRanking(@PathVariable Long competitionId) {
        return biathlonService.getFinalRanking(competitionId);
    }

    @PostMapping("/biathlon/{competitionId}/result")
    public ResponseEntity<BiathlonResultDTO> addBiathlonResult(
            @PathVariable Long competitionId, @RequestBody BiathlonResultDTO dto) {
        dto.setCompetitionId(competitionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(biathlonService.saveResult(dto));
    }

    // Olympics stats
    @GetMapping("/olympics/stats")
    public OlympicsStatsDTO getStats() {
        return statsService.getStats();
    }

    @GetMapping("/olympics/medals")
    public List<MedalTableDTO> getMedalTable() {
        return statsService.buildMedalTable();
    }
}
