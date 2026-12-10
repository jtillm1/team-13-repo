package com.example.MealShare.service;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.MealShare.entity.MealPlanEntity;
import com.example.MealShare.entity.SubscriptionEntity;
import com.example.MealShare.entity.SubscriptionEventEntity;
import com.example.MealShare.entity.SubscriptionEventType;
import com.example.MealShare.entity.SubscriptionStatus;
import com.example.MealShare.repository.SubscriptionEventRepository;
import com.example.MealShare.repository.SubscriptionRepository;

// the customer side of meal plan subscriptions: subscribe, edit and cancel
// every change also saves an event so it shows up in the cook's activity feed
@Service
public class CustomerSubscriptionService {

    public static final List<String> DAYS = List.of(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionEventRepository eventRepository;
    private final MealPlanService mealPlanService;
    private final CustomerService customerService;

    public CustomerSubscriptionService(
            SubscriptionRepository subscriptionRepository,
            SubscriptionEventRepository eventRepository,
            MealPlanService mealPlanService,
            CustomerService customerService) {
        this.subscriptionRepository = subscriptionRepository;
        this.eventRepository = eventRepository;
        this.mealPlanService = mealPlanService;
        this.customerService = customerService;
    }

    // US-3: subscribe to a plan; the weekday of the first delivery date becomes the delivery day
    @Transactional
    public SubscriptionEntity subscribe(Long customerId, Long planId, Integer servings,
                                        LocalDate firstDelivery, String notes) {
        OrderService.validateDetails(servings, firstDelivery, notes);

        MealPlanEntity plan = mealPlanService.getPlanById(planId);
        if (!plan.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This plan is no longer available");
        }
        if (subscriptionRepository.existsByCustomer_IdAndPlan_IdAndStatus(
                customerId, planId, SubscriptionStatus.ACTIVE)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You already have an active subscription to this plan");
        }

        String day = firstDelivery.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        SubscriptionEntity sub = new SubscriptionEntity();
        sub.setCustomer(customerService.getById(customerId));
        sub.setPlan(plan);
        sub.setServings(servings);
        sub.setDeliveryDay(day);
        sub.setNotes(notes == null ? "" : notes.trim());
        sub.setPriceAtSignup(plan.getPrice());
        sub.setStatus(SubscriptionStatus.ACTIVE);
        SubscriptionEntity saved = subscriptionRepository.save(sub);

        logEvent(saved, SubscriptionEventType.SUBSCRIBED,
                servings + " serving(s) per delivery, delivered on " + day + "s");
        return saved;
    }

    public List<SubscriptionEntity> getSubscriptionsForCustomer(Long customerId) {
        return subscriptionRepository.findByCustomer_IdOrderByCreatedDateDescIdDesc(customerId);
    }

    // 404 if it doesn't exist, 403 if it belongs to someone else
    public SubscriptionEntity getOwnedSubscription(Long id, Long customerId) {
        SubscriptionEntity sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subscription not found"));
        if (!sub.getCustomer().getId().equals(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "That subscription doesn't belong to your account");
        }
        return sub;
    }

    // change servings, delivery day or notes; only an event is saved if something actually changed
    @Transactional
    public SubscriptionEntity update(Long id, Long customerId, Integer servings,
                                     String deliveryDay, String notes) {
        SubscriptionEntity sub = getOwnedSubscription(id, customerId);

        if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A cancelled subscription can't be edited");
        }
        if (servings == null || servings < 1 || servings > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Servings must be between 1 and 20");
        }
        if (deliveryDay == null || !DAYS.contains(deliveryDay)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please choose a delivery day");
        }
        String newNotes = notes == null ? "" : notes.trim();
        if (newNotes.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Notes must be 500 characters or fewer");
        }

        List<String> changes = new ArrayList<>();
        if (!servings.equals(sub.getServings())) {
            changes.add("Servings changed from " + sub.getServings() + " to " + servings);
        }
        if (!deliveryDay.equals(sub.getDeliveryDay())) {
            changes.add("Delivery day changed from " + sub.getDeliveryDay() + " to " + deliveryDay);
        }
        String oldNotes = sub.getNotes() == null ? "" : sub.getNotes();
        if (!Objects.equals(oldNotes, newNotes)) {
            changes.add("Notes updated");
        }
        if (changes.isEmpty()) {
            return sub;
        }

        sub.setServings(servings);
        sub.setDeliveryDay(deliveryDay);
        sub.setNotes(newNotes);
        SubscriptionEntity saved = subscriptionRepository.save(sub);

        logEvent(saved, SubscriptionEventType.EDITED, String.join("; ", changes));
        return saved;
    }

    @Transactional
    public SubscriptionEntity cancel(Long id, Long customerId) {
        SubscriptionEntity sub = getOwnedSubscription(id, customerId);

        if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This subscription is already cancelled");
        }
        sub.setStatus(SubscriptionStatus.CANCELLED);
        sub.setCancelledDate(LocalDate.now());
        SubscriptionEntity saved = subscriptionRepository.save(sub);

        logEvent(saved, SubscriptionEventType.CANCELLED, "Cancelled by the customer");
        return saved;
    }

    // saves a row for the cook's activity page
    private void logEvent(SubscriptionEntity sub, SubscriptionEventType type, String details) {
        SubscriptionEventEntity event = new SubscriptionEventEntity();
        event.setSubscription(sub);
        event.setType(type);
        event.setDetails(details);
        eventRepository.save(event);
    }
}