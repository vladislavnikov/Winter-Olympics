package com.olympics.controller;

import com.olympics.dto.BiathlonResultDTO;
import com.olympics.service.AthleteService;
import com.olympics.service.BiathlonService;
import com.olympics.service.CompetitionService;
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
@RequestMapping("/biathlon")
@RequiredArgsConstructor
public class BiathlonController {

    private final BiathlonService biathlonService;
    private final AthleteService athleteService;
    private final CompetitionService competitionService;

    @GetMapping("/{competitionId}/ranking")
    public String ranking(@PathVariable Long competitionId, Model model,
                          @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("results", biathlonService.getFinalRanking(competitionId));
        model.addAttribute("competitionId", competitionId);
        model.addAttribute("competition", competitionService.findById(competitionId));
        model.addAttribute("isAdmin", isAdmin(user));
        return "biathlon/ranking";
    }

    @GetMapping("/{competitionId}/result/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String resultForm(@PathVariable Long competitionId, Model model) {
        BiathlonResultDTO dto = new BiathlonResultDTO();
        dto.setCompetitionId(competitionId);
        model.addAttribute("result", dto);
        model.addAttribute("competitionId", competitionId);
        model.addAttribute("athletes", athleteService.findAll());
        return "biathlon/result-form";
    }

    @PostMapping("/{competitionId}/result")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveResult(@PathVariable Long competitionId,
                             @Valid @ModelAttribute("result") BiathlonResultDTO dto,
                             BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("athletes", athleteService.findAll());
            return "biathlon/result-form";
        }
        dto.setCompetitionId(competitionId);
        biathlonService.saveResult(dto);
        ra.addFlashAttribute("success", "Biathlon result saved");
        return "redirect:/biathlon/" + competitionId + "/ranking";
    }

    private boolean isAdmin(OidcUser user) {
        if (user == null) return false;
        return user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
