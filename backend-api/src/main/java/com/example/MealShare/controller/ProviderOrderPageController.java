package com.example.MealShare.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.MealShare.entity.OrderEntity;
import com.example.MealShare.entity.ReviewEntity;
import com.example.MealShare.service.CookService;
import com.example.MealShare.service.OrderService;
import com.example.MealShare.service.ProviderActivityService;
import com.example.MealShare.service.ReviewService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// the cook's pages for one-time orders, subscription deliveries and review replies
// only the signed-in cook can open their own pages, same check as ProviderPageController
@Controller
public class ProviderOrderPageController {

    private final CookService cookService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final ProviderActivityService activityService;

    public ProviderOrderPageController(
            CookService cookService,
            OrderService orderService,
            ReviewService reviewService,
            ProviderActivityService activityService) {
        this.cookService = cookService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.activityService = activityService;
    }

    // ---------------- one-time orders ----------------

    @GetMapping("/providers/{id}/orders")
    public String orders(@PathVariable Long id, HttpSession session, Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        List<OrderEntity> orders = orderService.getOrdersForCook(id);
        model.addAttribute("orders", orders);
        model.addAttribute("activeCount", orders.stream().filter(OrderEntity::isActive).count());
        return "provider-orders";
    }

    @PostMapping("/providers/{id}/orders/{orderId}/delivered")
    public String markOrderDelivered(
            @PathVariable Long id,
            @PathVariable Long orderId,
            HttpSession session,
            RedirectAttributes redirect) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        try {
            orderService.markDeliveredByCook(orderId, id);
            redirect.addFlashAttribute("flash", "Order marked as delivered.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flash", e.getReason());
        }
        return "redirect:/providers/" + id + "/orders";
    }

    // ---------------- subscription deliveries ----------------

    @PostMapping("/providers/{id}/subscribers/{subscriptionId}/delivered")
    public String markSubscriptionDelivered(
            @PathVariable Long id,
            @PathVariable Long subscriptionId,
            HttpSession session,
            RedirectAttributes redirect) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        try {
            activityService.markDelivered(id, subscriptionId);
            redirect.addFlashAttribute("flash", "Delivery recorded.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flash", e.getReason());
        }
        return "redirect:/providers/" + id + "/subscribers";
    }

    // ---------------- reviews ----------------

    @GetMapping("/providers/{id}/reviews")
    public String reviews(@PathVariable Long id, HttpSession session, Model model) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        List<ReviewEntity> reviews = reviewService.getReviewsForCook(id);
        model.addAttribute("reviews", reviews);
        model.addAttribute("unansweredCount",
                reviews.stream().filter(r -> r.getReply() == null).count());
        return "provider-reviews";
    }

    @PostMapping("/providers/{id}/reviews/{reviewId}/reply")
    public String reply(
            @PathVariable Long id,
            @PathVariable Long reviewId,
            @RequestParam(defaultValue = "") String reply,
            HttpSession session,
            RedirectAttributes redirect) {
        cookService.getCookById(id);
        if (!isOwner(id, session)) {
            return "redirect:/providers/login";
        }
        try {
            reviewService.reply(id, reviewId, reply);
            redirect.addFlashAttribute("flash", "Your reply was posted.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flash", e.getReason());
        }
        return "redirect:/providers/" + id + "/reviews";
    }

    // ---------------- errors and helpers ----------------

    @ExceptionHandler(ResponseStatusException.class)
    public String handleError(
            ResponseStatusException e,
            HttpServletResponse response,
            Model model) {
        response.setStatus(e.getStatusCode().value());
        model.addAttribute("errorMessage", e.getReason());
        return "error";
    }

    private boolean isOwner(Long id, HttpSession session) {
        Object loggedIn = session.getAttribute("cookId");
        return loggedIn != null && loggedIn.equals(id);
    }
}