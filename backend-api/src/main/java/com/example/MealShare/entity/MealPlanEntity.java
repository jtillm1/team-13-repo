package com.example.MealShare.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// a meal plan a cook offers; customers subscribe to it (see SubscriptionEntity)
@Entity
@Table(name = "meal_plans")
public class MealPlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // the cook who owns the plan; hidden from json, responses carry cookId and cookName instead
    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "cook_id", nullable = false)
    private CookEntity cook;

    @NotBlank(message = "Plan name is required")
    @Column(nullable = false)
    private String name;

    @Size(max = 1000, message = "Description must be 1000 characters or fewer")
    @Column(length = 1000)
    private String description;

    // price per delivery
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 6, fraction = 2, message = "Price can have at most 2 decimal places")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Frequency is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanFrequency frequency;

    @NotNull(message = "Meals per delivery is required")
    @Min(value = 1, message = "Meals per delivery must be at least 1")
    @Max(value = 50, message = "Meals per delivery can be at most 50")
    @Column(nullable = false)
    private Integer mealsPerDelivery;

    // same idea as the cook's dietaryOptions, for example Vegan or Gluten-Free
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "meal_plan_dietary_options",
            joinColumns = @JoinColumn(name = "plan_id")
    )
    @Column(name = "dietary_option")
    private List<String> dietaryOptions = new ArrayList<>();

    // hidden plans stay with their current subscribers but customers cannot find them
    private boolean active = true;

    public MealPlanEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CookEntity getCook() { return cook; }
    public void setCook(CookEntity cook) { this.cook = cook; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public PlanFrequency getFrequency() { return frequency; }
    public void setFrequency(PlanFrequency frequency) { this.frequency = frequency; }

    public Integer getMealsPerDelivery() { return mealsPerDelivery; }
    public void setMealsPerDelivery(Integer mealsPerDelivery) { this.mealsPerDelivery = mealsPerDelivery; }

    public List<String> getDietaryOptions() { return dietaryOptions; }
    public void setDietaryOptions(List<String> dietaryOptions) {
        this.dietaryOptions = dietaryOptions == null
                ? new ArrayList<>()
                : new ArrayList<>(dietaryOptions);
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @JsonProperty(value = "cookId", access = JsonProperty.Access.READ_ONLY)
    public Long getCookId() {
        return cook == null ? null : cook.getId();
    }

    @JsonProperty(value = "cookName", access = JsonProperty.Access.READ_ONLY)
    public String getCookName() {
        return cook == null ? null : cook.getName();
    }
}
