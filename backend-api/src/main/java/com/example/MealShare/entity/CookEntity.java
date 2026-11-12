package com.example.MealShare.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cooks")
public class CookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "First name is required.")
    private String firstName;

    @NotBlank(message = "Last name is required.")
    private String lastName;

    // The business / cook name customers see
    @NotBlank(message = "Business name is required.")
    @Column(nullable = false)
    private String name;

    @Size(max = 1000, message = "Description must be 1000 characters or fewer.")
    @Column(length = 1000)
    private String description;

    @NotBlank(message = "Email is required.")
    @Email(message = "Email must be a valid address.")
    @Column(nullable = false, unique = true)
    private String email;

    // WRITE_ONLY: accepted in incoming JSON, never sent back in responses.
    // Length is checked in CookService so that PUT can leave it out.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    private String location;

    private String phone;

    @Pattern(regexp = "^[$]{1,3}$", message = "Price range must be $, $$ or $$$.")
    private String priceRange;

    // e.g. Italian, Mexican, American, Asian, Mediterranean
    @Convert(converter = StringListConverter.class)
    @Column(length = 500)
    private List<String> cuisineTags = new ArrayList<>();

    // e.g. Vegetarian, Vegan, Gluten-Free, Dairy-Free, High-Protein
    @Convert(converter = StringListConverter.class)
    @Column(length = 500)
    private List<String> dietaryTags = new ArrayList<>();

    @DecimalMin(value = "0.0", message = "Rating must be between 0 and 5.")
    @DecimalMax(value = "5.0", message = "Rating must be between 0 and 5.")
    private Double rating;

    private LocalDate joinedDate;

    public CookEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public List<String> getCuisineTags() { return cuisineTags; }
    public void setCuisineTags(List<String> cuisineTags) {
        this.cuisineTags = cuisineTags == null ? new ArrayList<>() : new ArrayList<>(cuisineTags);
    }

    public List<String> getDietaryTags() { return dietaryTags; }
    public void setDietaryTags(List<String> dietaryTags) {
        this.dietaryTags = dietaryTags == null ? new ArrayList<>() : new ArrayList<>(dietaryTags);
    }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }
}