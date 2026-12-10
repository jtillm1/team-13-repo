package com.example.MealShare.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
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
import com.example.MealShare.entity.OrderStatus;
import com.example.MealShare.entity.ReviewEntity;
import com.example.MealShare.entity.SubscriptionEntity;
import com.example.MealShare.entity.SubscriptionStatus;
import com.example.MealShare.service.CustomerSubscriptionService;
import com.example.MealShare.service.OrderService;
import com.example.MealShare.service.ReviewService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// handles the customer's orders, meal plan subscriptions and reviews
@Controller
public class CustomerOrderPageController {

    private final OrderService orderService;
    private final CustomerSubscriptionService subscriptionService;
    private final ReviewService reviewService;

    public CustomerOrderPageController(
            OrderService orderService,
            CustomerSubscriptionService subscriptionService,
            ReviewService reviewService) {
        this.orderService = orderService;
        this.subscriptionService = subscriptionService;
        this.reviewService = reviewService;
    }

    // ---------- US-3: order once, or subscribe ----------

    @PostMapping("/orders")
    public String place(
            @RequestParam Long cookId,
            @RequestParam Long planId,
            @RequestParam String orderType,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "") String notes,
            HttpSession session,
            RedirectAttributes redirect) {

        Long customerId = currentCustomer(session);
        if (customerId == null) {
            redirect.addFlashAttribute("flash", "Please log in to place an order.");
            return "redirect:/customers/login";
        }

        try {
            if ("SUBSCRIBE".equals(orderType)) {
                SubscriptionEntity sub =
                        subscriptionService.subscribe(customerId, planId, quantity, date, notes);
                return "redirect:/subscriptions/" + sub.getId() + "/confirmation";
            }
            OrderEntity order = orderService.create(customerId, planId, quantity, date, notes);
            return "redirect:/orders/" + order.getId() + "/confirmation";

        } catch (ResponseStatusException e) {
            // go back to the order form on the cook's page and show what was wrong
            redirect.addFlashAttribute("orderError", e.getReason());
            return "redirect:/browse-cooks/" + cookId + "?plan=" + planId + "#order";
        }
    }

    @GetMapping("/orders/{id}/confirmation")
    public String orderConfirmation(@PathVariable Long id, HttpSession session, Model model) {
        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        OrderEntity order = orderService.getOwnedOrder(id, customerId);
        model.addAttribute("confirmationTitle", "Order confirmed!");
        model.addAttribute("confirmationText",
                order.getQuantity() + " x " + order.getPlan().getName()
                        + " from " + order.getPlan().getCookName()
                        + " will arrive on " + order.getDeliveryDate()
                        + ". Total: $" + String.format("%.2f", order.getTotal()) + ".");
        return "order-confirmation";
    }

    @GetMapping("/subscriptions/{id}/confirmation")
    public String subscriptionConfirmation(@PathVariable Long id, HttpSession session, Model model) {
        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        SubscriptionEntity sub = subscriptionService.getOwnedSubscription(id, customerId);
        model.addAttribute("confirmationTitle", "You're subscribed!");
        model.addAttribute("confirmationText",
                sub.getServings() + " serving(s) of " + sub.getPlanName()
                        + " from " + sub.getPlan().getCookName()
                        + ", delivered every " + sub.getDeliveryDay()
                        + ". $" + String.format("%.2f", sub.getPriceAtSignup()) + " per delivery.");
        return "order-confirmation";
    }

    // ---------- dashboard actions on orders ----------

    @PostMapping("/orders/{id}/received")
    public String received(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        orderService.markReceived(id, customerId);
        redirect.addFlashAttribute("flash", "Order marked as received. You can now leave a review.");
        return "redirect:/customers/" + customerId;
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        orderService.cancel(id, customerId);
        redirect.addFlashAttribute("flash", "Your order was cancelled.");
        return "redirect:/customers/" + customerId;
    }

    // ---------- dashboard actions on subscriptions ----------

    @GetMapping("/subscriptions/{id}/edit")
    public String editSubscription(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        SubscriptionEntity sub = subscriptionService.getOwnedSubscription(id, customerId);
        if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
            redirect.addFlashAttribute("flash", "A cancelled subscription can't be edited.");
            return "redirect:/customers/" + customerId;
        }
        return subscriptionForm(model, sub, sub.getServings(), sub.getDeliveryDay(), sub.getNotes(), null);
    }

    @PostMapping("/subscriptions/{id}")
    public String updateSubscription(
            @PathVariable Long id,
            @RequestParam(required = false) Integer servings,
            @RequestParam(defaultValue = "") String deliveryDay,
            @RequestParam(defaultValue = "") String notes,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        try {
            subscriptionService.update(id, customerId, servings, deliveryDay, notes);
            redirect.addFlashAttribute("flash", "Your subscription was updated.");
            return "redirect:/customers/" + customerId;

        } catch (ResponseStatusException e) {
            SubscriptionEntity sub = subscriptionService.getOwnedSubscription(id, customerId);
            return subscriptionForm(model, sub, servings, deliveryDay, notes, e.getReason());
        }
    }

    @PostMapping("/subscriptions/{id}/cancel")
    public String cancelSubscription(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        subscriptionService.cancel(id, customerId);
        redirect.addFlashAttribute("flash", "Your subscription was cancelled.");
        return "redirect:/customers/" + customerId;
    }

    // ---------- US-4: reviews ----------

    @GetMapping("/orders/{id}/review")
    public String reviewForm(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        OrderEntity order = orderService.getOwnedOrder(id, customerId);

        // only a received order that hasn't been reviewed yet
        if (order.getStatus() != OrderStatus.DELIVERED || order.isReviewed()) {
            redirect.addFlashAttribute("flash",
                    "You can only review an order you've received, and only once.");
            return "redirect:/customers/" + customerId;
        }
        model.addAttribute("order", order);
        return "review-form";
    }

    @PostMapping("/orders/{id}/review")
    public String submitReview(
            @PathVariable Long id,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "") String comment,
            HttpSession session,
            RedirectAttributes redirect,
            Model model) {

        Long customerId = currentCustomer(session);
        if (customerId == null) {
            return "redirect:/customers/login";
        }
        try {
            ReviewEntity review = reviewService.create(customerId, id, rating, comment);
            redirect.addFlashAttribute("flash",
                    "Thanks! Your review is now visible on the cook's profile.");
            return "redirect:/browse-cooks/" + review.getCook().getId();

        } catch (ResponseStatusException e) {
            model.addAttribute("order", orderService.getOwnedOrder(id, customerId));
            model.addAttribute("error", e.getReason());
            model.addAttribute("comment", comment);
            return "review-form";
        }
    }

    // ---------- errors and helpers ----------

    @ExceptionHandler(ResponseStatusException.class)
    public String handleError(ResponseStatusException e, HttpServletResponse response, Model model) {
        response.setStatus(e.getStatusCode().value());
        model.addAttribute("errorMessage", e.getReason());
        return "error";
    }

    private String subscriptionForm(Model model, SubscriptionEntity sub, Integer servings,
                                    String deliveryDay, String notes, String error) {
        model.addAttribute("subscription", sub);
        model.addAttribute("servings", servings);
        model.addAttribute("deliveryDay", deliveryDay);
        model.addAttribute("notes", notes == null ? "" : notes);
        model.addAttribute("days", CustomerSubscriptionService.DAYS);
        model.addAttribute("error", error);
        return "subscription-form";
    }

    // the id of the signed-in customer, or null for a guest
    private Long currentCustomer(HttpSession session) {
        return (Long) session.getAttribute("customerId");
    }
}