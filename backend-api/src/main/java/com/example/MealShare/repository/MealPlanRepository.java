package com.example.MealShare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MealShare.entity.MealPlanEntity;

// gives us built-in database methods for the meal_plans table
public interface MealPlanRepository extends JpaRepository<MealPlanEntity, Long> {

    // one cook's plans, hidden ones included
    List<MealPlanEntity> findByCook_IdOrderByNameAsc(Long cookId);

    // plans customers are allowed to see
    List<MealPlanEntity> findByActiveTrue();

    long countByCook_IdAndActiveTrue(Long cookId);

    boolean existsByCook_Id(Long cookId);
}
