package com.example.MealShare.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.MealShare.entity.MealPlanEntity;
import com.example.MealShare.entity.OrderEntity;
import com.example.MealShare.entity.OrderStatus;
import com.example.MealShare.repository.OrderRepository;

// service contains the rules for one-time orders
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final MealPlanService mealPlanService;

    public OrderService(
            OrderRepository orderRepository,
            CustomerService customerService,
            MealPlanService mealPlanService) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.mealPlanService = mealPlanService;
    }

    // shared by orders and subscriptions: quantity 1-20, a date that isn't in the past, short notes
    public static void validateDetails(Integer quantity, LocalDate date, String notes) {
        if (quantity == null || quantity < 1 || quantity > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantity must be between 1 and 20");
        }
        if (date == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please choose a date");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The date can't be in the past");
        }
        if (notes != null && notes.trim().length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Notes must be 500 characters or fewer");
        }
    }

    // US-3: place a one-time order
    public OrderEntity create(Long customerId, Long planId, Integer quantity,
                              LocalDate deliveryDate, String notes) {
        validateDetails(quantity, deliveryDate, notes);

        MealPlanEntity plan = mealPlanService.getPlanById(planId);
        if (!plan.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This plan is no longer available");
        }

        OrderEntity order = new OrderEntity();
        order.setCustomer(customerService.getById(customerId));
        order.setPlan(plan);
        order.setQuantity(quantity);
        order.setDeliveryDate(deliveryDate);
        order.setNotes(notes == null ? "" : notes.trim());
        order.setTotal(plan.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus(OrderStatus.ACTIVE);
        return orderRepository.save(order);
    }

    public List<OrderEntity> getOrdersForCustomer(Long customerId) {
        return orderRepository.findByCustomer_IdOrderByPlacedAtDescIdDesc(customerId);
    }

    // 404 if the order doesn't exist, 403 if it belongs to someone else
    public OrderEntity getOwnedOrder(Long orderId, Long customerId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "That order doesn't belong to your account");
        }
        return order;
    }

    // the customer confirms the food arrived, which unlocks the review
    public OrderEntity markReceived(Long orderId, Long customerId) {
        OrderEntity order = getOwnedOrder(orderId, customerId);
        if (order.getStatus() != OrderStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only an active order can be marked as received");
        }
        order.setStatus(OrderStatus.DELIVERED);
        return orderRepository.save(order);
    }

    public OrderEntity cancel(Long orderId, Long customerId) {
        OrderEntity order = getOwnedOrder(orderId, customerId);
        if (order.getStatus() != OrderStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only an active order can be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    // the cook's side: every one-time order placed for this cook's plans
    public List<OrderEntity> getOrdersForCook(Long cookId) {
        return orderRepository.findByPlan_Cook_IdOrderByPlacedAtDescIdDesc(cookId);
    }

    // the cook confirms the food was delivered, which also unlocks the customer's review
    public OrderEntity markDeliveredByCook(Long orderId, Long cookId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getPlan().getCook().getId().equals(cookId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "That order isn't for one of your plans");
        }
        if (order.getStatus() != OrderStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only an active order can be marked as delivered");
        }
        order.setStatus(OrderStatus.DELIVERED);
        return orderRepository.save(order);
    }

    // called by the review service after a review is saved
    public void markReviewed(OrderEntity order) {
        order.setReviewed(true);
        orderRepository.save(order);
    }
}