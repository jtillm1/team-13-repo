package com.example.MealShare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MealShare.entity.SubscriptionEventEntity;

// gives us built-in database methods for the subscription_events table
public interface SubscriptionEventRepository extends JpaRepository<SubscriptionEventEntity, Long> {

    // events for one cook's plans, newest first
    List<SubscriptionEventEntity> findBySubscription_Plan_Cook_IdOrderByCreatedAtDescIdDesc(Long cookId);

    List<SubscriptionEventEntity> findBySubscription_Plan_Cook_IdAndSeenByProviderFalse(Long cookId);

    long countBySubscription_Plan_Cook_IdAndSeenByProviderFalse(Long cookId);
void deleteBySubscription_Customer_Id(Long customerId);
}
