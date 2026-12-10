package com.example.MealShare.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.entity.OrderEntity;
import com.example.MealShare.entity.OrderStatus;
import com.example.MealShare.entity.ReviewEntity;
import com.example.MealShare.repository.CookRepository;
import com.example.MealShare.repository.ReviewRepository;

// service contains the rules for ratings and reviews
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CookRepository cookRepository;
    private final OrderService orderService;

    public ReviewService(
            ReviewRepository reviewRepository,
            CookRepository cookRepository,
            OrderService orderService) {
        this.reviewRepository = reviewRepository;
        this.cookRepository = cookRepository;
        this.orderService = orderService;
    }

    // US-4: only for an order the customer received, and only once per order
    @Transactional
    public ReviewEntity create(Long customerId, Long orderId, Integer rating, String comment) {
        OrderEntity order = orderService.getOwnedOrder(orderId, customerId);

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "You can only review an order you have received");
        }
        if (order.isReviewed()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You already reviewed this order");
        }
        if (rating == null || rating < 1 || rating > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please choose a star rating");
        }
        String text = comment == null ? "" : comment.trim();
        if (text.length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Reviews must be 1000 characters or fewer");
        }

        CookEntity cook = order.getPlan().getCook();

        ReviewEntity review = new ReviewEntity();
        review.setCustomer(order.getCustomer());
        review.setCook(cook);
        review.setOrder(order);
        review.setRating(rating);
        review.setComment(text);
        ReviewEntity saved = reviewRepository.save(review);

        orderService.markReviewed(order);
        refreshCookRating(cook);
        return saved;
    }

    public List<ReviewEntity> getReviewsForCook(Long cookId) {
        return reviewRepository.findByCook_IdOrderByCreatedAtDescIdDesc(cookId);
    }

    // US: a cook answers a review of their own; replying again replaces the earlier reply
    @Transactional
    public ReviewEntity reply(Long cookId, Long reviewId, String reply) {
        ReviewEntity review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));
        if (!review.getCook().getId().equals(cookId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "That review isn't about one of your meal plans");
        }
        String text = reply == null ? "" : reply.trim();
        if (text.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please write a reply");
        }
        if (text.length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Replies must be 1000 characters or fewer");
        }
        review.setReply(text);
        review.setRepliedAt(LocalDateTime.now());
        return reviewRepository.save(review);
    }

    // the cook's rating becomes the average of all their reviews
    private void refreshCookRating(CookEntity cook) {
        double average = reviewRepository.findByCook_Id(cook.getId()).stream()
                .mapToInt(ReviewEntity::getRating)
                .average()
                .orElse(0);
        cook.setRating(Math.round(average * 10) / 10.0);
        cookRepository.save(cook);
    }
}