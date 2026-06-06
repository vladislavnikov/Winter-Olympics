package com.olympics.service;

import com.olympics.dto.AthleteDTO;
import com.olympics.entity.Athlete;
import com.olympics.entity.UserRole;
import com.olympics.exception.AccessDeniedException;
import com.olympics.exception.ResourceNotFoundException;
import com.olympics.mapper.OlympicsMapper;
import com.olympics.repository.AthleteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AthleteService {

    private final AthleteRepository athleteRepository;
    private final OlympicsMapper mapper;

    public List<AthleteDTO> findAll() {
        return athleteRepository.findAll().stream()
                .filter(a -> UserRole.ATHLETE == a.getUserRole())
                .map(mapper::toAthleteDTO)
                .collect(Collectors.toList());
    }

    public AthleteDTO findById(Long id) {
        Athlete athlete = athleteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete", id));
        return mapper.toAthleteDTO(athlete);
    }

    public AthleteDTO findByKeycloakId(String keycloakId) {
        return athleteRepository.findByKeycloakUserId(keycloakId)
                .map(mapper::toAthleteDTO)
                .orElse(null);
    }

    public AthleteDTO save(AthleteDTO dto) {
        Athlete athlete = mapper.toAthlete(dto);
        return mapper.toAthleteDTO(athleteRepository.save(athlete));
    }

    public void saveBasic(AthleteDTO dto) {
        if (athleteRepository.existsByKeycloakUserId(dto.getKeycloakUserId())) return;
        Athlete athlete = new Athlete();
        athlete.setKeycloakUserId(dto.getKeycloakUserId());
        athlete.setName(dto.getName());
        athlete.setCountry("Unknown");
        athlete.setUserRole(dto.getUserRole() != null ? dto.getUserRole() : UserRole.ATHLETE);
        athleteRepository.save(athlete);
    }

    public AthleteDTO update(Long id, AthleteDTO dto, String requesterKeycloakId, boolean isAdmin) {
        Athlete existing = athleteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete", id));

        if (!isAdmin && !existing.getKeycloakUserId().equals(requesterKeycloakId)) {
            throw new AccessDeniedException("You can only edit your own profile");
        }

        existing.setName(dto.getName());
        existing.setCountry(dto.getCountry());
        if (dto.getGender() != null) existing.setGender(dto.getGender());
        if (dto.getDateOfBirth() != null) existing.setDateOfBirth(dto.getDateOfBirth());
        return mapper.toAthleteDTO(athleteRepository.save(existing));
    }

    public void delete(Long id, String requesterKeycloakId, boolean isAdmin) {
        Athlete existing = athleteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete", id));
        if (!isAdmin && !existing.getKeycloakUserId().equals(requesterKeycloakId)) {
            throw new AccessDeniedException("You can only delete your own profile");
        }
        athleteRepository.delete(existing);
    }
}
