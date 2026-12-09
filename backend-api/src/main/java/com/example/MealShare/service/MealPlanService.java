package com.example.MealShare.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.entity.MealPlanEntity;
import com.example.MealShare.entity.SubscriptionStatus;
import com.example.MealShare.repository.MealPlanRepository;
import com.example.MealShare.repository.SubscriptionRepository;

// service contains the rules and operations for meal plans
// cooks create and manage plans; customers browse the active ones
@Service
public class MealPlanService {

    private final MealPlanRepository mealPlanRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CookService cookService;

    // spring injects what the service needs
    public MealPlanService(
            MealPlanRepository mealPlanRepository,
            SubscriptionRepository subscriptionRepository,
            CookService cookService) {
        this.mealPlanRepository = mealPlanRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.cookService = cookService;
    }

    // returns all of one cook's plans, including hidden ones
    public List<MealPlanEntity> getPlansByCook(Long cookId) {
        cookService.getCookById(cookId); // 404 if the cook does not exist
        return mealPlanRepository.findByCook_IdOrderByNameAsc(cookId);
    }

    // returns the plans customers can see (active only), optionally narrowed to the cook's
    // cuisine and/or a dietary option on the plan
    public List<MealPlanEntity> getActivePlans(String cuisine, String diet) {
        return mealPlanRepository.findByActiveTrue().stream()
                .filter(p -> cuisine == null || cuisine.isBlank()
                        || (p.getCook().getCuisine() != null
                        && p.getCook().getCuisine().equalsIgnoreCase(cuisine.trim())))
                .filter(p -> diet == null || diet.isBlank()
                        || p.getDietaryOptions().stream()
                        .anyMatch(d -> d.equalsIgnoreCase(diet.trim())))
                .toList();
    }

    public MealPlanEntity getPlanById(Long id) {
        return mealPlanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Meal plan not found with id " + id
                ));
    }

    // returns a plan only if it belongs to this cook, so one cook cannot touch another's plan
    public MealPlanEntity getPlanForCook(Long cookId, Long planId) {
        MealPlanEntity plan = getPlanById(planId);
        if (!plan.getCookId().equals(cookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Meal plan not found with id " + planId
            );
        }
        return plan;
    }

    public MealPlanEntity createPlan(Long cookId, MealPlanEntity plan) {
        CookEntity cook = cookService.getCookById(cookId);
        plan.setId(null); // makes sure the database creates a new row
        plan.setCook(cook);
        return mealPlanRepository.save(plan);
    }

    public MealPlanEntity updatePlan(Long planId, MealPlanEntity updated) {
        MealPlanEntity existing = getPlanById(planId);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setFrequency(updated.getFrequency());
        existing.setMealsPerDelivery(updated.getMealsPerDelivery());
        existing.setDietaryOptions(updated.getDietaryOptions());
        // current subscribers keep the price they signed up at (priceAtSignup)
        return mealPlanRepository.save(existing);
    }

    // hides (false) or shows (true) a plan for new customers; current subscribers are not affected
    public MealPlanEntity setActive(Long planId, boolean active) {
        MealPlanEntity plan = getPlanById(planId);
        plan.setActive(active);
        return mealPlanRepository.save(plan);
    }

    // deletes a plan that never had a subscriber; otherwise it should be hidden instead
    public void deletePlan(Long planId) {
        MealPlanEntity plan = getPlanById(planId);
        if (subscriptionRepository.existsByPlan_Id(planId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This plan has subscribers, so it can't be deleted. Hide it instead"
            );
        }
        mealPlanRepository.delete(plan);
    }

    public long countActiveSubscribers(Long planId) {
        return subscriptionRepository.countByPlan_IdAndStatus(planId, SubscriptionStatus.ACTIVE);
    }

    public long countActivePlans(Long cookId) {
        return mealPlanRepository.countByCook_IdAndActiveTrue(cookId);
    }
}
