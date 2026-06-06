package com.olympics.controller.api;

import com.olympics.dto.AthleteDTO;
import com.olympics.service.AthleteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/athletes")
@RequiredArgsConstructor
public class AthleteRestController {

    private final AthleteService athleteService;

    @GetMapping
    public List<AthleteDTO> getAll() {
        return athleteService.findAll();
    }

    @GetMapping("/{id}")
    public AthleteDTO getById(@PathVariable Long id) {
        return athleteService.findById(id);
    }

    @PostMapping
    public ResponseEntity<AthleteDTO> create(@Valid @RequestBody AthleteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteService.save(dto));
    }

    @PutMapping("/{id}")
    public AthleteDTO update(@PathVariable Long id, @Valid @RequestBody AthleteDTO dto) {
        return athleteService.update(id, dto, null, true);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        athleteService.delete(id, null, true);
        return ResponseEntity.noContent().build();
    }
}
