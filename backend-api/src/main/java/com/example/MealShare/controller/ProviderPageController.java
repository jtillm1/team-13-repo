package com.example.MealShare.controller;

import com.example.MealShare.dto.LoginForm;
import com.example.MealShare.dto.ProfileForm;
import com.example.MealShare.dto.RegisterForm;
import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.service.CookService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Cook (provider) web pages, rendered on the server with FreeMarker (US-5).
 * Talks to CookService directly; the REST API in CookController is unchanged.
 */
@Controller
@RequestMapping("/provider")
public class ProviderPageController {

    private static final String SESSION_COOK_ID = "cookId";

    private final CookService cookService;

    public ProviderPageController(CookService cookService) {
        this.cookService = cookService;
    }

    // ---------------- Sign up ----------------

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("form", new RegisterForm());
        noErrors(model);
        return "provider/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           Model model, HttpSession session) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match.");
        }
        if (!result.hasErrors()) {
            try {
                CookEntity cook = new CookEntity();
                cook.setFirstName(form.getFirstName().trim());
                cook.setLastName(form.getLastName().trim());
                cook.setName(form.getBusinessName().trim());
                cook.setEmail(form.getEmail());
                cook.setPassword(form.getPassword());

                CookEntity saved = cookService.createCook(cook);
                session.setAttribute(SESSION_COOK_ID, saved.getId());
                return "redirect:/provider/profile"; // straight into the catering profile
            } catch (ResponseStatusException ex) {
                result.reject("service", ex.getReason());
            }
        }
        addErrors(model, result);
        return "provider/register";
    }

    // ---------------- Log in / out ----------------

    @GetMapping("/login")
    public String showLogin(Model model) {
        model.addAttribute("form", new LoginForm());
        noErrors(model);
        return "provider/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") LoginForm form, BindingResult result,
                        Model model, HttpSession session) {
        if (!result.hasErrors()) {
            try {
                CookEntity cook = cookService.login(form.getEmail(), form.getPassword());
                session.setAttribute(SESSION_COOK_ID, cook.getId());
                return "redirect:/provider/dashboard";
            } catch (ResponseStatusException ex) {
                result.reject("login", ex.getReason());
            }
        }
        addErrors(model, result);
        return "provider/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ---------------- Dashboard ----------------

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session, RedirectAttributes redirect) {
        CookEntity cook = currentCook(session);
        if (cook == null) {
            return loginRedirect(redirect);
        }
        addCookModel(model, cook);
        return "provider/dashboard";
    }

    // ---------------- Catering profile ----------------

    @GetMapping("/profile")
    public String showProfile(Model model, HttpSession session, RedirectAttributes redirect) {
        CookEntity cook = currentCook(session);
        if (cook == null) {
            return loginRedirect(redirect);
        }
        model.addAttribute("form", ProfileForm.from(cook));
        addCookModel(model, cook);
        noErrors(model);
        return "provider/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                              Model model, HttpSession session, RedirectAttributes redirect) {
        CookEntity cook = currentCook(session);
        if (cook == null) {
            return loginRedirect(redirect);
        }
        if (!result.hasErrors()) {
            try {
                // PUT-style update: send every field. The password, rating and joined date
                // are left empty on purpose so the service keeps the current values.
                CookEntity changes = new CookEntity();
                changes.setFirstName(cook.getFirstName());
                changes.setLastName(cook.getLastName());
                changes.setEmail(cook.getEmail());
                changes.setName(form.getBusinessName().trim());
                changes.setDescription(trimToNull(form.getDescription()));
                changes.setLocation(trimToNull(form.getLocation()));
                changes.setPhone(trimToNull(form.getPhone()));
                changes.setPriceRange(form.getPriceRange());
                changes.setCuisineTags(form.getCuisineTags());
                changes.setDietaryTags(form.getDietaryTags());

                cookService.updateCook(cook.getId(), changes);
                redirect.addFlashAttribute("saved", true);
                return "redirect:/provider/profile"; // redirect so a refresh does not resubmit
            } catch (ResponseStatusException ex) {
                result.reject("service", ex.getReason());
            }
        }
        addCookModel(model, cook);
        addErrors(model, result);
        return "provider/profile";
    }

    // ---------------- Helpers ----------------

    /** The signed-in cook, or null when nobody is signed in or the account no longer exists. */
    private CookEntity currentCook(HttpSession session) {
        Object id = session.getAttribute(SESSION_COOK_ID);
        if (!(id instanceof Long cookId)) {
            return null;
        }
        try {
            return cookService.getCookById(cookId);
        } catch (ResponseStatusException ex) {
            session.invalidate(); // the account was deleted
            return null;
        }
    }

    private String loginRedirect(RedirectAttributes redirect) {
        redirect.addFlashAttribute("notice", "Please log in to continue.");
        return "redirect:/provider/login";
    }

    /** Values the dashboard and profile pages show, prepared as text. */
    private void addCookModel(Model model, CookEntity cook) {
        boolean complete = cook.getDescription() != null && !cook.getDescription().isBlank()
                && !cook.getCuisineTags().isEmpty();
        String rating = cook.getRating() == null
                ? "New"
                : "\u2605 " + String.format(Locale.US, "%.1f", cook.getRating());
        String joined = cook.getJoinedDate() == null ? "-" : cook.getJoinedDate().toString();

        model.addAttribute("cook", cook);
        model.addAttribute("profileComplete", complete);
        model.addAttribute("ratingText", rating);
        model.addAttribute("joinedText", joined);
        model.addAttribute("cuisineCount", cook.getCuisineTags().size());
    }

    private void addErrors(Model model, BindingResult result) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        List<String> globalErrors = result.getGlobalErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .toList();
        model.addAttribute("errors", fieldErrors);
        model.addAttribute("globalErrors", globalErrors);
    }

    private void noErrors(Model model) {
        model.addAttribute("errors", Map.of());
        model.addAttribute("globalErrors", List.of());
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}