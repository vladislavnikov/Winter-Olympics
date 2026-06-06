package com.olympics.controller;

import com.olympics.service.OlympicsStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final OlympicsStatsService statsService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stats", statsService.getStats());
        return "home";
    }

    @GetMapping("/olympics/medals")
    public String medalTable(Model model) {
        model.addAttribute("medalTable", statsService.buildMedalTable());
        return "olympics/medals";
    }
}
