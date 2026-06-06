package com.olympics.controller;

import com.olympics.dto.AthleteDTO;
import com.olympics.service.AthleteService;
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
@RequestMapping("/athletes")
@RequiredArgsConstructor
public class AthleteController {

    private final AthleteService athleteService;

    @GetMapping
    public String list(Model model, @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("athletes", athleteService.findAll());
        model.addAttribute("isAdmin", isAdmin(user));
        return "athletes/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model,
                       @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("athlete", athleteService.findById(id));
        model.addAttribute("isAdmin", isAdmin(user));
        return "athletes/view";
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public String myProfile(@AuthenticationPrincipal OidcUser user, Model model) {
        AthleteDTO athlete = athleteService.findByKeycloakId(user.getSubject());
        if (athlete == null) return "redirect:/athletes/me/edit";
        model.addAttribute("athlete", athlete);
        model.addAttribute("isAdmin", isAdmin(user));
        model.addAttribute("isOwner", true);
        return "athletes/view";
    }

    @GetMapping("/me/edit")
    @PreAuthorize("isAuthenticated()")
    public String editMyProfile(@AuthenticationPrincipal OidcUser user, Model model) {
        AthleteDTO athlete = athleteService.findByKeycloakId(user.getSubject());
        if (athlete == null) {
            athlete = new AthleteDTO();
            athlete.setKeycloakUserId(user.getSubject());
            athlete.setName(user.getFullName() != null ? user.getFullName() : user.getPreferredUsername());
        }
        model.addAttribute("athlete", athlete);
        return "athletes/form";
    }

    @PostMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public String saveMyProfile(@Valid @ModelAttribute("athlete") AthleteDTO dto,
                                BindingResult result,
                                @AuthenticationPrincipal OidcUser user,
                                RedirectAttributes ra) {
        if (result.hasErrors()) return "athletes/form";
        dto.setKeycloakUserId(user.getSubject());
        if (dto.getId() == null) {
            athleteService.save(dto);
        } else {
            athleteService.update(dto.getId(), dto, user.getSubject(), isAdmin(user));
        }
        ra.addFlashAttribute("success", "Profile saved successfully");
        return "redirect:/athletes/me";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editAthlete(@PathVariable Long id, Model model) {
        model.addAttribute("athlete", athleteService.findById(id));
        return "athletes/form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public String updateAthlete(@PathVariable Long id,
                                @Valid @ModelAttribute("athlete") AthleteDTO dto,
                                BindingResult result,
                                @AuthenticationPrincipal OidcUser user,
                                RedirectAttributes ra) {
        if (result.hasErrors()) return "athletes/form";
        athleteService.update(id, dto, user.getSubject(), isAdmin(user));
        ra.addFlashAttribute("success", "Athlete updated");
        return "redirect:/athletes/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("isAuthenticated()")
    public String deleteAthlete(@PathVariable Long id,
                                @AuthenticationPrincipal OidcUser user,
                                RedirectAttributes ra) {
        athleteService.delete(id, user.getSubject(), isAdmin(user));
        ra.addFlashAttribute("success", "Athlete deleted");
        return "redirect:/athletes";
    }

    private boolean isAdmin(OidcUser user) {
        if (user == null) return false;
        return user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
