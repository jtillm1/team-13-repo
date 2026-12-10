package com.example.MealShare.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.MealShare.entity.SubscriptionEntity;
import com.example.MealShare.entity.SubscriptionEventEntity;
import com.example.MealShare.entity.SubscriptionStatus;
import com.example.MealShare.repository.SubscriptionEventRepository;
import com.example.MealShare.repository.SubscriptionRepository;

// what a cook sees about their subscribers: who is subscribed, and the feed of
// subscribe / edit / cancel events
// creating, editing and cancelling subscriptions belongs to the customer side
@Service
public class ProviderActivityService {

    private final CookService cookService;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionEventRepository eventRepository;

    public ProviderActivityService(
            CookService cookService,
            SubscriptionRepository subscriptionRepository,
            SubscriptionEventRepository eventRepository) {
        this.cookService = cookService;
        this.subscriptionRepository = subscriptionRepository;
        this.eventRepository = eventRepository;
    }

    // every subscription to this cook's plans, newest first
    public List<SubscriptionEntity> getSubscriptions(Long cookId) {
        cookService.getCookById(cookId); // 404 if the cook does not exist
        return subscriptionRepository.findByPlan_Cook_IdOrderByCreatedDateDescIdDesc(cookId);
    }

    // the cook records that this subscriber's delivery went out today
    @Transactional
    public SubscriptionEntity markDelivered(Long cookId, Long subscriptionId) {
        SubscriptionEntity sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subscription not found"));
        if (!sub.getPlan().getCook().getId().equals(cookId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "That subscription isn't for one of your plans");
        }
        if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only an active subscription can be delivered");
        }
        sub.setLastDeliveredDate(LocalDate.now());
        return subscriptionRepository.save(sub);
    }

    public long countActiveSubscribers(Long cookId) {
        return subscriptionRepository.countByPlan_Cook_IdAndStatus(cookId, SubscriptionStatus.ACTIVE);
    }

    // subscribe / edit / cancel events for this cook's plans, newest first
    public List<SubscriptionEventEntity> getActivity(Long cookId) {
        cookService.getCookById(cookId);
        return eventRepository.findBySubscription_Plan_Cook_IdOrderByCreatedAtDescIdDesc(cookId);
    }

    public long countNewActivity(Long cookId) {
        return eventRepository.countBySubscription_Plan_Cook_IdAndSeenByProviderFalse(cookId);
    }

    // marks every event for this cook as seen (called after the activity page is shown)
    @Transactional
    public void markActivitySeen(Long cookId) {
        List<SubscriptionEventEntity> unseen =
                eventRepository.findBySubscription_Plan_Cook_IdAndSeenByProviderFalse(cookId);
        unseen.forEach(e -> e.setSeenByProvider(true));
        eventRepository.saveAll(unseen);
    }
}