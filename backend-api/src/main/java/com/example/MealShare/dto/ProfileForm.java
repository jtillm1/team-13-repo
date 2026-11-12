package com.example.MealShare.dto;

import com.example.MealShare.entity.CookEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/** Fields of the catering profile page. Only these can be changed from the form. */
public class ProfileForm {

    @NotBlank(message = "Business name is required.")
    private String businessName;

    @Size(max = 1000, message = "Description must be 1000 characters or fewer.")
    private String description;

    private String location;

    private String phone;

    @Pattern(regexp = "^[$]{1,3}$", message = "Price range must be $, $$ or $$$.")
    private String priceRange = "$$";

    private List<String> cuisineTags = new ArrayList<>();

    private List<String> dietaryTags = new ArrayList<>();

    /** Fills the form with a cook's saved profile. */
    public static ProfileForm from(CookEntity cook) {
        ProfileForm form = new ProfileForm();
        form.businessName = cook.getName();
        form.description = cook.getDescription();
        form.location = cook.getLocation();
        form.phone = cook.getPhone();
        if (cook.getPriceRange() != null) {
            form.priceRange = cook.getPriceRange();
        }
        form.cuisineTags = new ArrayList<>(cook.getCuisineTags());
        form.dietaryTags = new ArrayList<>(cook.getDietaryTags());
        return form;
    }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public List<String> getCuisineTags() { return cuisineTags; }
    public void setCuisineTags(List<String> cuisineTags) { this.cuisineTags = cuisineTags; }

    public List<String> getDietaryTags() { return dietaryTags; }
    public void setDietaryTags(List<String> dietaryTags) { this.dietaryTags = dietaryTags; }
}