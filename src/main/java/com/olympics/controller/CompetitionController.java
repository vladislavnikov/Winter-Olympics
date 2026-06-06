package com.olympics.controller;

import com.olympics.dto.CompetitionDTO;
import com.olympics.entity.CompetitionType;
import com.olympics.entity.Gender;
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
@RequestMapping("/competitions")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    @GetMapping
    public String list(Model model,
                       @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("competitions", competitionService.findAll());
        model.addAttribute("isAdmin", isAdmin(user));
        return "competitions/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model,
                       @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("competition", competitionService.findById(id));
        model.addAttribute("isAdmin", isAdmin(user));
        return "competitions/view";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newForm(Model model) {
        model.addAttribute("competition", new CompetitionDTO());
        model.addAttribute("types", CompetitionType.values());
        model.addAttribute("genders", Gender.values());
        return "competitions/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String create(@Valid @ModelAttribute("competition") CompetitionDTO dto,
                         BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("types", CompetitionType.values());
            model.addAttribute("genders", Gender.values());
            return "competitions/form";
        }
        competitionService.save(dto);
        ra.addFlashAttribute("success", "Competition created");
        return "redirect:/competitions";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("competition", competitionService.findById(id));
        model.addAttribute("types", CompetitionType.values());
        model.addAttribute("genders", Gender.values());
        return "competitions/form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("competition") CompetitionDTO dto,
                         BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("types", CompetitionType.values());
            model.addAttribute("genders", Gender.values());
            return "competitions/form";
        }
        competitionService.update(id, dto);
        ra.addFlashAttribute("success", "Competition updated");
        return "redirect:/competitions";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        competitionService.delete(id);
        ra.addFlashAttribute("success", "Competition deleted");
        return "redirect:/competitions";
    }

    private boolean isAdmin(OidcUser user) {
        if (user == null) return false;
        return user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
