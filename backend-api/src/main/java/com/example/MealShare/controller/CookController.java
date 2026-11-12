package com.example.MealShare.controller;

import com.example.MealShare.dto.LoginRequest;
import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.service.CookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cooks")
public class CookController {

    private final CookService cookService;

    public CookController(CookService cookService) {
        this.cookService = cookService;
    }

    // GET /api/cooks  or  /api/cooks?cuisine=Asian
    @GetMapping
    public List<CookEntity> getCooks(@RequestParam(required = false) String cuisine) {
        if (cuisine != null && !cuisine.isBlank()) {
            return cookService.getCooksByCuisine(cuisine);
        }
        return cookService.getAllCooks();
    }

    @GetMapping("/{id}")
    public CookEntity getCook(@PathVariable Long id) {
        return cookService.getCookById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CookEntity createCook(@Valid @RequestBody CookEntity cook) {
        return cookService.createCook(cook);
    }

    @PutMapping("/{id}")
    public CookEntity updateCook(@PathVariable Long id, @Valid @RequestBody CookEntity cook) {
        return cookService.updateCook(id, cook);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCook(@PathVariable Long id) {
        cookService.deleteCook(id);
    }

    // POST /api/cooks/login  { "email": "...", "password": "..." }
    @PostMapping("/login")
    public CookEntity login(@Valid @RequestBody LoginRequest request) {
        return cookService.login(request.email(), request.password());
    }
}