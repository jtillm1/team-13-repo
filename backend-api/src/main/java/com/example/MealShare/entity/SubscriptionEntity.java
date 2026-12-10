package com.example.MealShare.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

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

// a customer's subscription to a meal plan
// the customer side creates, edits and cancels these (and saves a SubscriptionEventEntity each time)
// the cook side only reads them
@Entity
@Table(name = "subscriptions")
public class SubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private MealPlanEntity plan;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    // servings per delivery the customer chose
    @Column(nullable = false)
    private Integer servings = 1;

    // for example Monday
    private String deliveryDay;

    @Column(length = 500)
    private String notes;

    // the plan's price when the customer signed up, so a later price change does not alter it
    @Column(precision = 8, scale = 2)
    private BigDecimal priceAtSignup;

    private LocalDate createdDate;

    private LocalDate cancelledDate;

    // the last time the cook marked a delivery for this subscription
    private LocalDate lastDeliveredDate;

    public SubscriptionEntity() {
    }

    // fills in the dates and price if the customer side did not
    @PrePersist
    void setDefaults() {
        if (createdDate == null) {
            createdDate = LocalDate.now();
        }
        if (priceAtSignup == null && plan != null) {
            priceAtSignup = plan.getPrice();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MealPlanEntity getPlan() { return plan; }
    public void setPlan(MealPlanEntity plan) { this.plan = plan; }

    public CustomerEntity getCustomer() { return customer; }
    public void setCustomer(CustomerEntity customer) { this.customer = customer; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }

    public String getDeliveryDay() { return deliveryDay; }
    public void setDeliveryDay(String deliveryDay) { this.deliveryDay = deliveryDay; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public BigDecimal getPriceAtSignup() { return priceAtSignup; }
    public void setPriceAtSignup(BigDecimal priceAtSignup) { this.priceAtSignup = priceAtSignup; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    public LocalDate getLastDeliveredDate() { return lastDeliveredDate; }
    public void setLastDeliveredDate(LocalDate lastDeliveredDate) { this.lastDeliveredDate = lastDeliveredDate; }

    public LocalDate getCancelledDate() { return cancelledDate; }
    public void setCancelledDate(LocalDate cancelledDate) { this.cancelledDate = cancelledDate; }

    @JsonProperty(value = "planId", access = JsonProperty.Access.READ_ONLY)
    public Long getPlanId() { return plan == null ? null : plan.getId(); }

    @JsonProperty(value = "planName", access = JsonProperty.Access.READ_ONLY)
    public String getPlanName() { return plan == null ? null : plan.getName(); }

    @JsonProperty(value = "customerId", access = JsonProperty.Access.READ_ONLY)
    public Long getCustomerId() { return customer == null ? null : customer.getId(); }

    @JsonProperty(value = "customerName", access = JsonProperty.Access.READ_ONLY)
    public String getCustomerName() {
        return customer == null ? null : customer.getFirstName() + " " + customer.getLastName();
    }

    @JsonProperty(value = "customerEmail", access = JsonProperty.Access.READ_ONLY)
    public String getCustomerEmail() { return customer == null ? null : customer.getEmail(); }
}