package com.olympics.controller;

import com.olympics.dto.SkiSlalomResultDTO;
import com.olympics.service.AthleteService;
import com.olympics.service.CompetitionService;
import com.olympics.service.SkiSlalomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/slalom")
@RequiredArgsConstructor
public class SkiSlalomController {

    private final SkiSlalomService skiSlalomService;
    private final AthleteService athleteService;
    private final CompetitionService competitionService;

    @GetMapping("/{competitionId}/ranking")
    public String ranking(@PathVariable Long competitionId, Model model,
                          @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("run1Ranking", skiSlalomService.getRun1Ranking(competitionId));
        model.addAttribute("finalRanking", skiSlalomService.getFinalRanking(competitionId));
        model.addAttribute("competitionId", competitionId);
        model.addAttribute("competition", competitionService.findById(competitionId));
        model.addAttribute("isAdmin", isAdmin(user));
        return "slalom/ranking";
    }

    @GetMapping("/{competitionId}/run1/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String run1Form(@PathVariable Long competitionId, Model model) {
        SkiSlalomResultDTO dto = new SkiSlalomResultDTO();
        dto.setCompetitionId(competitionId);
        model.addAttribute("result", dto);
        model.addAttribute("competitionId", competitionId);
        model.addAttribute("athletes", athleteService.findAll());
        return "slalom/run1-form";
    }

    @PostMapping("/{competitionId}/run1")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveRun1(@PathVariable Long competitionId,
                           @Valid @ModelAttribute("result") SkiSlalomResultDTO dto,
                           BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("athletes", athleteService.findAll());
            return "slalom/run1-form";
        }
        dto.setCompetitionId(competitionId);
        skiSlalomService.saveRun1Result(dto);
        ra.addFlashAttribute("success", "Run 1 result saved");
        return "redirect:/slalom/" + competitionId + "/ranking";
    }

    @PostMapping("/{competitionId}/run2/{resultId}")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveRun2(@PathVariable Long competitionId,
                           @PathVariable Long resultId,
                           @RequestParam(required = false) Double run2Time,
                           @RequestParam(defaultValue = "false") boolean dnf,
                           RedirectAttributes ra) {
        skiSlalomService.saveRun2Result(resultId, run2Time, dnf);
        ra.addFlashAttribute("success", "Run 2 result saved");
        return "redirect:/slalom/" + competitionId + "/ranking";
    }

    private boolean isAdmin(OidcUser user) {
        if (user == null) return false;
        return user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
