package com.example.MealShare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MealShare.entity.OrderEntity;

// gives us built-in database methods for the orders table
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    // one customer's orders, newest first
    List<OrderEntity> findByCustomer_IdOrderByPlacedAtDescIdDesc(Long customerId);

    // used to stop a plan from being deleted while orders still point at it
    boolean existsByPlan_Id(Long planId);

    void deleteByCustomer_Id(Long customerId);
}