package com.areainsider.controller;

import com.areainsider.dto.request.ReviewRequest;
import com.areainsider.dto.response.ApiResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.dto.response.ReviewResponse;
import com.areainsider.enums.ReviewCategory;
import com.areainsider.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Area review management APIs")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @Operation(summary = "Create review", description = "Add a new review for an area")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @Valid @RequestBody ReviewRequest request) {

        ReviewResponse reviewResponse = reviewService.createReview(request);

        return new ResponseEntity<>(
                ApiResponse.success(reviewResponse, "Review created successfully"),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "Get review by ID", description = "Get review details by ID")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewById(
            @PathVariable String reviewId) {

        ReviewResponse reviewResponse = reviewService.getReviewById(reviewId);

        return ResponseEntity.ok(
                ApiResponse.success(reviewResponse, "Review retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}")
    @Operation(summary = "Get reviews by area", description = "Get all reviews for an area")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getReviewsByArea(
            @PathVariable String areaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sortBy) {

        PagedResponse<ReviewResponse> reviews = reviewService.getReviewsByArea(
                areaId, page, size, sortBy);

        return ResponseEntity.ok(
                ApiResponse.success(reviews, "Reviews retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}/category/{category}")
    @Operation(summary = "Get reviews by category", description = "Get reviews for an area by category")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getReviewsByAreaAndCategory(
            @PathVariable String areaId,
            @PathVariable ReviewCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ReviewResponse> reviews = reviewService.getReviewsByAreaAndCategory(
                areaId, category, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(reviews, "Reviews retrieved successfully")
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get reviews by user", description = "Get all reviews by a user")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getReviewsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ReviewResponse> reviews = reviewService.getReviewsByUser(userId, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(reviews, "Reviews retrieved successfully")
        );
    }

    @GetMapping("/my-reviews")
    @Operation(summary = "Get my reviews", description = "Get current user's reviews")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getMyReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ReviewResponse> reviews = reviewService.getMyReviews(page, size);

        return ResponseEntity.ok(
                ApiResponse.success(reviews, "Reviews retrieved successfully")
        );
    }

    @PutMapping("/{reviewId}")
    @Operation(summary = "Update review", description = "Update an existing review")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable String reviewId,
            @Valid @RequestBody ReviewRequest request) {

        ReviewResponse reviewResponse = reviewService.updateReview(reviewId, request);

        return ResponseEntity.ok(
                ApiResponse.success(reviewResponse, "Review updated successfully")
        );
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete review", description = "Delete a review")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<String>> deleteReview(
            @PathVariable String reviewId) {

        reviewService.deleteReview(reviewId);

        return ResponseEntity.ok(
                ApiResponse.success("Review deleted successfully")
        );
    }

    @PostMapping("/{reviewId}/upvote")
    @Operation(summary = "Upvote review", description = "Upvote or remove upvote from a review")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ReviewResponse>> upvoteReview(
            @PathVariable String reviewId) {

        ReviewResponse reviewResponse = reviewService.upvoteReview(reviewId);

        return ResponseEntity.ok(
                ApiResponse.success(reviewResponse, "Vote updated successfully")
        );
    }

    @PostMapping("/{reviewId}/downvote")
    @Operation(summary = "Downvote review", description = "Downvote or remove downvote from a review")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ReviewResponse>> downvoteReview(
            @PathVariable String reviewId) {

        ReviewResponse reviewResponse = reviewService.downvoteReview(reviewId);

        return ResponseEntity.ok(
                ApiResponse.success(reviewResponse, "Vote updated successfully")
        );
    }

    @GetMapping("/area/{areaId}/top")
    @Operation(summary = "Get top reviews", description = "Get top 5 most upvoted reviews for an area")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getTopReviews(
            @PathVariable String areaId) {

        List<ReviewResponse> reviews = reviewService.getTopReviews(areaId);

        return ResponseEntity.ok(
                ApiResponse.success(reviews, "Top reviews retrieved successfully")
        );
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent reviews", description = "Get 10 most recent reviews")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getRecentReviews() {

        List<ReviewResponse> reviews = reviewService.getRecentReviews();

        return ResponseEntity.ok(
                ApiResponse.success(reviews, "Recent reviews retrieved successfully")
        );
    }
}