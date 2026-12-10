package com.example.MealShare.controller;

import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.service.CookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** Home page: shows a few real cooks from the database. */
@Controller
public class HomeController {

    private static final int PREVIEW_COUNT = 6;

    private final CookService cookService;

    public HomeController(CookService cookService) {
        this.cookService = cookService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<CookEntity> cooks = cookService.getAllCooks().stream().limit(PREVIEW_COUNT).toList();
        model.addAttribute("featuredCooks", cooks);
        return "index";
    }
}