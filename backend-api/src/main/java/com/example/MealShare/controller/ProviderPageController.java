package com.example.MealShare.controller;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.entity.MealPlanEntity;
import com.example.MealShare.entity.PlanFrequency;
import com.example.MealShare.entity.SubscriptionEntity;
import com.example.MealShare.entity.SubscriptionEventEntity;
import com.example.MealShare.entity.SubscriptionStatus;
import com.example.MealShare.service.CookService;
import com.example.MealShare.service.MealPlanService;
import com.example.MealShare.service.ProviderActivityService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// cook (provider) web pages, rendered with freemarker
// same layout as CustomerPageController: sign up, log in, dashboard, profile settings,
// plus meal plans, subscribers and the activity feed
// the page controller talks to the services, never to the repositories
@Controller
public class ProviderPageController {

    private static final List<String> CUISINES =
            List.of("Italian", "Mexican", "American", "Asian", "Mediterranean");

    private static final List<String> DIETS =
            List.of("Vegetarian", "Vegan", "Gluten-Free", "Dairy-Free", "High-Protein");

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.US);

    private final CookService cookService;
    private final MealPlanService mealPlanService;
    private final ProviderActivityService activityService;

    public ProviderPageController(
            CookService cookService,
            MealPlanService mealPlanService,
            ProviderActivityService activityService) {
        this.cookService = cookService;
        this.mealPlanService = mealPlanService;
        this.activityService = activityService;
    }

    // ---------------- sign up ----------------

    @GetMapping("/providers/new")
    public String registerForm(Model model) {
        return formView(model, new CookEntity(), new HashMap<>(), false, "/providers");
    }

    @PostMapping("/providers")
    public String register(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String confirmPassword,
            HttpSession session,
            Model model) {

        Map<String, String> errors = new HashMap<>();
        if (name.isBlank()) {
            errors.put("name", "Business name is required");
        }
        if (email.isBlank()) {
            errors.put("email", "Email is required");
        } else if (!EMAIL.matcher(email.trim()).matches()) {
            errors.put("email", "Enter a valid email address");
        }
        if (password.length() < 6) {
            errors.put("password", "Password must be at least 6 characters");
        } else if (!password.equals(confirmPassword)) {
            errors.put("confirmPassword", "Passwords do not match");
        }

        CookEntity cook = new CookEntity();
        cook.setName(name.trim());
        cook.setEmail(email.trim());

        if (errors.isEmpty()) {
            cook.setPassword(password);
            try {
                CookEntity saved = cookService.createCook(cook);
                startSession(session, saved);
                // straight into the profile so the cook can add cuisine and dietary options
                return "redirect:/providers/" + saved.getId() + "/edit";
            } catch (ResponseStatusException e) {
                errors.put(
                        e.getStatusCode().value() == 409 ? "email" : "password",
                        e.getReason()
                );
            }
        }
        return formView(model, cook, errors, false, "/providers");
    }

    // ---------------- log in / out ----------------

    @GetMapping("/providers/login")
    public String loginForm() {
        return "provider-login";
    }

    @PostMapping("/providers/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        try {
            CookEntity cook = cookService.login(email, password);
            startSession(session, cook);
            return "redirect:/providers/" + cook.getId();
        } catch (ResponseStatusException e) {
            model.addAttribute("loginError", e.getReason());
            model.addAttribute("email", email);
            return "provider-login";
        }
    }

    @GetMapping("/providers/logout")
    public String logout(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("flash", "You have been logged out.");
        return "redirect:/";
    }

    // ---------------- dashboard ----------------

    @GetMapping("/providers/{id}")
    public String dashboard(@PathVariable Long id, HttpSession session, Model model) {
        CookEntity cook = cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        model.addAttribute("cook", cook);
        model.addAttribute("activePlanCount", mealPlanService.countActivePlans(id));
        model.addAttribute("subscriberCount", activityService.countActiveSubscribers(id));
        model.addAttribute("newActivityCount", activityService.countNewActivity(id));
        model.addAttribute("profileComplete",
                cook.getDescription() != null && !cook.getDescription().isBlank()
                        && cook.getCuisine() != null && !cook.getCuisine().isBlank());
        return "provider-dashboard";
    }

    // ---------------- profile settings ----------------

    @GetMapping("/providers/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        CookEntity cook = cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        return formView(model, cook, new HashMap<>(), true, "/providers/" + id);
    }

    @PostMapping("/providers/{id}")
    public String update(
            @PathVariable Long id,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "") String cuisine,
            @RequestParam(defaultValue = "") String imageUrl,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(required = false) List<String> dietaryOptions,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        CookEntity cook = cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }

        Map<String, String> errors = new HashMap<>();
        if (name.isBlank()) {
            errors.put("name", "Business name is required");
        }
        if (description.length() > 255) {
            errors.put("description", "Description must be 255 characters or fewer");
        }
        if (imageUrl.length() > 255) {
            errors.put("imageUrl", "Image link must be 255 characters or fewer");
        }
        if (!password.isBlank() && password.length() < 6) {
            errors.put("password", "Password must be at least 6 characters");
        }

        if (errors.isEmpty()) {
            try {
                // send every editable field; rating and join date are passed along unchanged
                CookEntity changes = new CookEntity();
                changes.setName(name.trim());
                changes.setDescription(description.isBlank() ? null : description.trim());
                changes.setEmail(cook.getEmail());
                changes.setCuisine(cuisine.isBlank() ? null : cuisine);
                changes.setImageUrl(imageUrl.isBlank() ? null : imageUrl.trim());
                changes.setDietaryOptions(dietaryOptions);
                changes.setRating(cook.getRating());
                if (!password.isBlank()) {
                    changes.setPassword(password); // left empty to keep the current password
                }
                CookEntity saved = cookService.updateCook(id, changes);
                session.setAttribute("cookName", saved.getName());
                redirect.addFlashAttribute("flash", "Your changes have been saved.");
                return "redirect:/providers/" + id;
            } catch (ResponseStatusException e) {
                errors.put("password", e.getReason());
            }
        }

        // show what the cook typed without changing the saved record
        CookEntity typed = new CookEntity();
        typed.setId(id);
        typed.setEmail(cook.getEmail());
        typed.setName(name);
        typed.setDescription(description);
        typed.setCuisine(cuisine);
        typed.setImageUrl(imageUrl);
        typed.setDietaryOptions(dietaryOptions);
        return formView(model, typed, errors, true, "/providers/" + id);
    }

    @PostMapping("/providers/{id}/delete")
    public String delete(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirect) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        try {
            cookService.deleteCook(id);
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flash", e.getReason());
            return "redirect:/providers/" + id + "/edit";
        }
        session.invalidate();
        redirect.addFlashAttribute("flash", "Your account was deleted.");
        return "redirect:/";
    }

    // ---------------- meal plans ----------------

    @GetMapping("/providers/{id}/plans")
    public String plans(@PathVariable Long id, HttpSession session, Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        List<Map<String, Object>> rows = mealPlanService.getPlansByCook(id).stream()
                .map(this::planRow)
                .toList();
        model.addAttribute("plans", rows);
        return "provider-plans";
    }

    @GetMapping("/providers/{id}/plans/new")
    public String newPlanForm(@PathVariable Long id, HttpSession session, Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        return planFormView(model, planValues("", "", "", "WEEKLY", "5", null),
                new HashMap<>(), "New meal plan", "/providers/" + id + "/plans", "Create plan");
    }

    @PostMapping("/providers/{id}/plans")
    public String createPlan(
            @PathVariable Long id,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "") String price,
            @RequestParam(defaultValue = "") String frequency,
            @RequestParam(defaultValue = "") String mealsPerDelivery,
            @RequestParam(required = false) List<String> dietaryOptions,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }

        Map<String, String> errors = new HashMap<>();
        MealPlanEntity plan = buildPlan(errors, name, description, price,
                frequency, mealsPerDelivery, dietaryOptions);
        if (errors.isEmpty()) {
            mealPlanService.createPlan(id, plan);
            redirect.addFlashAttribute("flash", "Plan created. Customers can now find it.");
            return "redirect:/providers/" + id + "/plans";
        }
        return planFormView(model,
                planValues(name, description, price, frequency, mealsPerDelivery, dietaryOptions),
                errors, "New meal plan", "/providers/" + id + "/plans", "Create plan");
    }

    @GetMapping("/providers/{id}/plans/{planId}/edit")
    public String editPlanForm(
            @PathVariable Long id,
            @PathVariable Long planId,
            HttpSession session,
            Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        MealPlanEntity plan = mealPlanService.getPlanForCook(id, planId);
        return planFormView(model,
                planValues(plan.getName(), plan.getDescription(), plan.getPrice().toPlainString(),
                        plan.getFrequency().name(), String.valueOf(plan.getMealsPerDelivery()),
                        plan.getDietaryOptions()),
                new HashMap<>(), "Edit meal plan",
                "/providers/" + id + "/plans/" + planId, "Save changes");
    }

    @PostMapping("/providers/{id}/plans/{planId}")
    public String updatePlan(
            @PathVariable Long id,
            @PathVariable Long planId,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "") String price,
            @RequestParam(defaultValue = "") String frequency,
            @RequestParam(defaultValue = "") String mealsPerDelivery,
            @RequestParam(required = false) List<String> dietaryOptions,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        mealPlanService.getPlanForCook(id, planId); // 404 if the plan is not theirs

        Map<String, String> errors = new HashMap<>();
        MealPlanEntity changes = buildPlan(errors, name, description, price,
                frequency, mealsPerDelivery, dietaryOptions);
        if (errors.isEmpty()) {
            mealPlanService.updatePlan(planId, changes);
            redirect.addFlashAttribute("flash", "Plan saved.");
            return "redirect:/providers/" + id + "/plans";
        }
        return planFormView(model,
                planValues(name, description, price, frequency, mealsPerDelivery, dietaryOptions),
                errors, "Edit meal plan",
                "/providers/" + id + "/plans/" + planId, "Save changes");
    }

    @PostMapping("/providers/{id}/plans/{planId}/deactivate")
    public String deactivatePlan(
            @PathVariable Long id, @PathVariable Long planId,
            HttpSession session, RedirectAttributes redirect) {
        return changePlan(id, planId, "hidden", session, redirect);
    }

    @PostMapping("/providers/{id}/plans/{planId}/activate")
    public String activatePlan(
            @PathVariable Long id, @PathVariable Long planId,
            HttpSession session, RedirectAttributes redirect) {
        return changePlan(id, planId, "shown", session, redirect);
    }

    @PostMapping("/providers/{id}/plans/{planId}/delete")
    public String deletePlan(
            @PathVariable Long id, @PathVariable Long planId,
            HttpSession session, RedirectAttributes redirect) {
        return changePlan(id, planId, "deleted", session, redirect);
    }

    // ---------------- subscribers and activity ----------------

    @GetMapping("/providers/{id}/subscribers")
    public String subscribers(@PathVariable Long id, HttpSession session, Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        List<SubscriptionEntity> subscriptions = activityService.getSubscriptions(id);
        model.addAttribute("subscriptions", subscriptions.stream().map(this::subscriptionRow).toList());
        model.addAttribute("activeCount", activityService.countActiveSubscribers(id));
        return "provider-subscribers";
    }

    @GetMapping("/providers/{id}/activity")
    public String activity(@PathVariable Long id, HttpSession session, Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        // build the rows first so the "New" labels show, then mark everything as seen
        List<Map<String, Object>> rows = activityService.getActivity(id).stream()
                .map(this::eventRow)
                .toList();
        activityService.markActivitySeen(id);
        model.addAttribute("events", rows);
        return "provider-activity";
    }

    // ---------------- errors ----------------

    // shows the error page with the message from the service (same as CustomerPageController)
    @ExceptionHandler(ResponseStatusException.class)
    public String handleError(
            ResponseStatusException e,
            HttpServletResponse response,
            Model model) {
        response.setStatus(e.getStatusCode().value());
        model.addAttribute("errorMessage", e.getReason());
        return "error";
    }

    // ---------------- helpers ----------------

    private String changePlan(
            Long id, Long planId, String action,
            HttpSession session, RedirectAttributes redirect) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        MealPlanEntity plan = mealPlanService.getPlanForCook(id, planId);
        try {
            switch (action) {
                case "hidden" -> mealPlanService.setActive(planId, false);
                case "shown" -> mealPlanService.setActive(planId, true);
                default -> mealPlanService.deletePlan(planId);
            }
            redirect.addFlashAttribute("flash", "\"" + plan.getName() + "\" was " + action + ".");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flash", e.getReason());
        }
        return "redirect:/providers/" + id + "/plans";
    }

    // turns the form text into a plan; adds a friendly message to errors for every bad value
    private MealPlanEntity buildPlan(
            Map<String, String> errors,
            String name, String description, String price,
            String frequency, String mealsPerDelivery, List<String> dietaryOptions) {

        MealPlanEntity plan = new MealPlanEntity();

        if (name.isBlank()) {
            errors.put("name", "Plan name is required");
        }
        plan.setName(name.trim());

        if (description.length() > 1000) {
            errors.put("description", "Description must be 1000 characters or fewer");
        }
        plan.setDescription(description.isBlank() ? null : description.trim());

        try {
            BigDecimal value = new BigDecimal(price.trim().replace("$", ""));
            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                errors.put("price", "Price must be greater than 0");
            } else if (value.compareTo(new BigDecimal("1000000")) >= 0) {
                errors.put("price", "Price must be under $1,000,000");
            } else if (value.stripTrailingZeros().scale() > 2) {
                errors.put("price", "Price can have at most 2 decimal places");
            } else {
                plan.setPrice(value.setScale(2));
            }
        } catch (NumberFormatException e) {
            errors.put("price", price.isBlank()
                    ? "Price is required"
                    : "Price must be a number, for example 49.99");
        }

        try {
            plan.setFrequency(PlanFrequency.valueOf(frequency.trim()));
        } catch (IllegalArgumentException e) {
            errors.put("frequency", "Choose how often the plan delivers");
        }

        try {
            int meals = Integer.parseInt(mealsPerDelivery.trim());
            if (meals < 1 || meals > 50) {
                errors.put("mealsPerDelivery", "Meals per delivery must be between 1 and 50");
            } else {
                plan.setMealsPerDelivery(meals);
            }
        } catch (NumberFormatException e) {
            errors.put("mealsPerDelivery", mealsPerDelivery.isBlank()
                    ? "Meals per delivery is required"
                    : "Meals per delivery must be a whole number");
        }

        plan.setDietaryOptions(dietaryOptions);
        return plan;
    }

    private String formView(
            Model model, CookEntity cook, Map<String, String> errors,
            boolean editing, String action) {
        model.addAttribute("cook", cook);
        model.addAttribute("errors", errors);
        model.addAttribute("editing", editing);
        model.addAttribute("formAction", action);
        model.addAttribute("cuisines", CUISINES);
        model.addAttribute("diets", DIETS);
        return "provider-form";
    }

    private String planFormView(
            Model model, Map<String, Object> form, Map<String, String> errors,
            String title, String action, String submitLabel) {
        List<Map<String, String>> frequencies = new ArrayList<>();
        for (PlanFrequency f : PlanFrequency.values()) {
            Map<String, String> option = new HashMap<>();
            option.put("value", f.name());
            option.put("label", f.getLabel());
            frequencies.add(option);
        }
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("submitLabel", submitLabel);
        model.addAttribute("diets", DIETS);
        model.addAttribute("frequencies", frequencies);
        return "provider-plan-form";
    }

    private Map<String, Object> planValues(
            String name, String description, String price,
            String frequency, String meals, List<String> dietaryOptions) {
        Map<String, Object> values = new HashMap<>();
        values.put("name", name == null ? "" : name);
        values.put("description", description == null ? "" : description);
        values.put("price", price);
        values.put("frequency", frequency);
        values.put("mealsPerDelivery", meals);
        values.put("dietaryOptions", dietaryOptions == null ? List.of() : dietaryOptions);
        return values;
    }

    private String money(BigDecimal amount) {
        return amount == null ? "-" : String.format(Locale.US, "$%.2f", amount);
    }

    private String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private Map<String, Object> planRow(MealPlanEntity plan) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", plan.getId());
        row.put("name", plan.getName());
        row.put("description", orDash(plan.getDescription()));
        row.put("price", money(plan.getPrice()));
        row.put("frequency", plan.getFrequency().getLabel());
        row.put("meals", plan.getMealsPerDelivery());
        row.put("diets", plan.getDietaryOptions());
        row.put("active", plan.isActive());
        row.put("subscribers", mealPlanService.countActiveSubscribers(plan.getId()));
        return row;
    }

    private Map<String, Object> subscriptionRow(SubscriptionEntity sub) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", sub.getId());
        row.put("lastDelivered", sub.getLastDeliveredDate() == null ? "not yet" : sub.getLastDeliveredDate().toString());
        row.put("customerName", sub.getCustomerName());
        row.put("customerEmail", sub.getCustomerEmail());
        row.put("planName", sub.getPlanName());
        row.put("status", sub.getStatus().getLabel());
        row.put("active", sub.getStatus() == SubscriptionStatus.ACTIVE);
        row.put("servings", sub.getServings());
        row.put("deliveryDay", orDash(sub.getDeliveryDay()));
        row.put("price", money(sub.getPriceAtSignup()));
        row.put("since", sub.getCreatedDate() == null ? "-" : sub.getCreatedDate().toString());
        row.put("cancelledOn", sub.getCancelledDate() == null ? "-" : sub.getCancelledDate().toString());
        row.put("notes", orDash(sub.getNotes()));
        return row;
    }

    private Map<String, Object> eventRow(SubscriptionEventEntity event) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("type", event.getType().getLabel());
        row.put("phrase", event.getType().getPhrase());
        row.put("customerName", event.getCustomerName());
        row.put("planName", event.getPlanName());
        row.put("details", orDash(event.getDetails()));
        row.put("when", event.getCreatedAt() == null ? "-" : event.getCreatedAt().format(WHEN));
        row.put("fresh", !event.isSeenByProvider());
        row.put("color", switch (event.getType()) {
            case SUBSCRIBED -> "#1b7f3b";
            case EDITED -> "#a86400";
            case CANCELLED -> "#b00020";
        });
        return row;
    }

    private void startSession(HttpSession session, CookEntity cook) {
        session.setAttribute("cookId", cook.getId());
        session.setAttribute("cookName", cook.getName());
    }

    private boolean isOwner(Long id, HttpSession session) {
        Object loggedIn = session.getAttribute("cookId");
        return loggedIn != null && loggedIn.equals(id);
    }
}