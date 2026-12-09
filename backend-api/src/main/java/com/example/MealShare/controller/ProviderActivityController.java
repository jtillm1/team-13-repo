package com.example.MealShare.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.MealShare.entity.SubscriptionEntity;
import com.example.MealShare.entity.SubscriptionEventEntity;
import com.example.MealShare.service.ProviderActivityService;

// rest api for what a cook sees about their subscribers (json)
@RestController
@RequestMapping("/api/cooks/{cookId}")
public class ProviderActivityController {

    private final ProviderActivityService activityService;

    public ProviderActivityController(ProviderActivityService activityService) {
        this.activityService = activityService;
    }

    // everyone subscribed to this cook's plans
    @GetMapping("/subscriptions")
    public List<SubscriptionEntity> getSubscriptions(@PathVariable Long cookId) {
        return activityService.getSubscriptions(cookId);
    }

    // subscribe / edit / cancel events, newest first
    @GetMapping("/activity")
    public List<SubscriptionEventEntity> getActivity(@PathVariable Long cookId) {
        return activityService.getActivity(cookId);
    }
}
