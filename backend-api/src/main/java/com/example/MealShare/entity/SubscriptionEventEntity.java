package com.example.MealShare.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

// one thing that happened to a subscription: a customer subscribed, edited or cancelled
// the customer side saves a row for every change; the cook's activity page reads them
@Entity
@Table(name = "subscription_events")
public class SubscriptionEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "subscription_id", nullable = false)
    private SubscriptionEntity subscription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionEventType type;

    // short description of the change, for example "Servings changed from 2 to 4"
    @Column(length = 500)
    private String details;

    private LocalDateTime createdAt;

    // false until the cook opens the activity page
    private boolean seenByProvider = false;

    public SubscriptionEventEntity() {
    }

    @PrePersist
    void setDefaults() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public SubscriptionEntity getSubscription() { return subscription; }
    public void setSubscription(SubscriptionEntity subscription) { this.subscription = subscription; }

    public SubscriptionEventType getType() { return type; }
    public void setType(SubscriptionEventType type) { this.type = type; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isSeenByProvider() { return seenByProvider; }
    public void setSeenByProvider(boolean seenByProvider) { this.seenByProvider = seenByProvider; }

    @JsonProperty(value = "subscriptionId", access = JsonProperty.Access.READ_ONLY)
    public Long getSubscriptionId() { return subscription == null ? null : subscription.getId(); }

    @JsonProperty(value = "planName", access = JsonProperty.Access.READ_ONLY)
    public String getPlanName() { return subscription == null ? null : subscription.getPlanName(); }

    @JsonProperty(value = "customerName", access = JsonProperty.Access.READ_ONLY)
    public String getCustomerName() { return subscription == null ? null : subscription.getCustomerName(); }
}
