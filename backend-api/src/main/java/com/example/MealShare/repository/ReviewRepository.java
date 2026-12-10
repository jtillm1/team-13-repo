package com.example.MealShare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MealShare.entity.ReviewEntity;

// gives us built-in database methods for the reviews table
public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {

    List<ReviewEntity> findByCook_IdOrderByCreatedAtDescIdDesc(Long cookId);

    List<ReviewEntity> findByCook_Id(Long cookId);

    void deleteByCustomer_Id(Long customerId);
}