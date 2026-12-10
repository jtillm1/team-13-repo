package com.example.MealShare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MealShare.entity.SubscriptionEntity;
import com.example.MealShare.entity.SubscriptionStatus;

// gives us built-in database methods for the subscriptions table
public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    // every subscription to one cook's plans, newest first
    List<SubscriptionEntity> findByPlan_Cook_IdOrderByCreatedDateDescIdDesc(Long cookId);

    long countByPlan_Cook_IdAndStatus(Long cookId, SubscriptionStatus status);

    long countByPlan_IdAndStatus(Long planId, SubscriptionStatus status);

    boolean existsByPlan_Id(Long planId);

    // one customer's subscriptions, newest first
List<SubscriptionEntity> findByCustomer_IdOrderByCreatedDateDescIdDesc(Long customerId);

// stops a customer from subscribing twice to the same plan
boolean existsByCustomer_IdAndPlan_IdAndStatus(Long customerId, Long planId, SubscriptionStatus status);

void deleteByCustomer_Id(Long customerId);
}
