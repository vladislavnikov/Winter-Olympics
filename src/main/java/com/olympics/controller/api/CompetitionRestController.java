package com.olympics.controller.api;

import com.olympics.dto.CompetitionDTO;
import com.olympics.service.CompetitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competitions")
@RequiredArgsConstructor
public class CompetitionRestController {

    private final CompetitionService competitionService;

    @GetMapping
    public List<CompetitionDTO> getAll() {
        return competitionService.findAll();
    }

    @GetMapping("/{id}")
    public CompetitionDTO getById(@PathVariable Long id) {
        return competitionService.findById(id);
    }

    @PostMapping
    public ResponseEntity<CompetitionDTO> create(@Valid @RequestBody CompetitionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(competitionService.save(dto));
    }

    @PutMapping("/{id}")
    public CompetitionDTO update(@PathVariable Long id, @Valid @RequestBody CompetitionDTO dto) {
        return competitionService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        competitionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
