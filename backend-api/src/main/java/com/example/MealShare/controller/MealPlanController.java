package com.example.MealShare.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.MealShare.entity.MealPlanEntity;
import com.example.MealShare.service.MealPlanService;

import jakarta.validation.Valid;

// rest api for meal plans (json), next to the cook and customer controllers
@RestController
@RequestMapping("/api")
public class MealPlanController {

    private final MealPlanService mealPlanService;

    public MealPlanController(MealPlanService mealPlanService) {
        this.mealPlanService = mealPlanService;
    }

    // a cook creates a plan
    @PostMapping("/cooks/{cookId}/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public MealPlanEntity createPlan(
            @PathVariable Long cookId,
            @Valid @RequestBody MealPlanEntity plan) {
        return mealPlanService.createPlan(cookId, plan);
    }

    // all of a cook's plans, including hidden ones
    @GetMapping("/cooks/{cookId}/plans")
    public List<MealPlanEntity> getPlansByCook(@PathVariable Long cookId) {
        return mealPlanService.getPlansByCook(cookId);
    }

    // plans customers can browse: /api/plans, ?cuisine=Italian, ?diet=Vegan
    @GetMapping("/plans")
    public List<MealPlanEntity> getActivePlans(
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String diet) {
        return mealPlanService.getActivePlans(cuisine, diet);
    }

    @GetMapping("/plans/{id}")
    public MealPlanEntity getPlan(@PathVariable Long id) {
        return mealPlanService.getPlanById(id);
    }

    @PutMapping("/plans/{id}")
    public MealPlanEntity updatePlan(
            @PathVariable Long id,
            @Valid @RequestBody MealPlanEntity plan) {
        return mealPlanService.updatePlan(id, plan);
    }

    // hides a plan from customers (current subscribers keep it)
    @PutMapping("/plans/{id}/deactivate")
    public MealPlanEntity deactivatePlan(@PathVariable Long id) {
        return mealPlanService.setActive(id, false);
    }

    @PutMapping("/plans/{id}/activate")
    public MealPlanEntity activatePlan(@PathVariable Long id) {
        return mealPlanService.setActive(id, true);
    }

    // only works for a plan that never had a subscriber (409 otherwise)
    @DeleteMapping("/plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlan(@PathVariable Long id) {
        mealPlanService.deletePlan(id);
    }
}
