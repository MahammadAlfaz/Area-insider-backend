package com.areainsider.service;

import com.areainsider.dto.request.ReviewRequest;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.dto.response.ReviewResponse;
import com.areainsider.enums.ReviewCategory;
import com.areainsider.exception.BadRequestException;
import com.areainsider.exception.ResourceNotFoundException;
import com.areainsider.exception.UnauthorizedException;
import com.areainsider.model.Review;
import com.areainsider.model.User;
import com.areainsider.repository.ReviewRepository;
import com.areainsider.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AreaService areaService;
    private final UserService userService;

    @Autowired
    public ReviewService(ReviewRepository reviewRepository,
                         AreaService areaService,
                         UserService userService) {
        this.reviewRepository = reviewRepository;
        this.areaService = areaService;
        this.userService = userService;
    }

    // Create new review
    public ReviewResponse createReview(ReviewRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to add a review");
        }

        // Check if area exists
        if (!areaService.areaExists(request.getAreaId())) {
            throw new ResourceNotFoundException("Area", "id", request.getAreaId());
        }

        // Check if user already reviewed this area with same category
        if (reviewRepository.existsByAreaIdAndUserIdAndCategory(
                request.getAreaId(), userId, request.getCategory())) {
            throw new BadRequestException(
                    "You have already reviewed this area for " + request.getCategory());
        }

        // Get user details
        User user = userService.getUserEntity(userId);

        // Create review
        Review review = Review.builder()
                .areaId(request.getAreaId())
                .userId(userId)
                .userName(user.getFullName())
                .userProfileImage(user.getProfileImage())
                .category(request.getCategory())
                .subCategory(request.getSubCategory())
                .rating(request.getRating())
                .title(request.getTitle())
                .description(request.getDescription())
                .photos(request.getPhotos())
                .upvotes(0)
                .downvotes(0)
                .isVerified(false)
                .isActive(true)
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update area ratings
        areaService.updateAreaRatings(request.getAreaId());

        return ReviewResponse.fromReview(savedReview, userId);
    }

    // Get review by ID
    public ReviewResponse getReviewById(String reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        String currentUserId = SecurityUtils.getCurrentUserId();
        return ReviewResponse.fromReview(review, currentUserId);
    }

    // Get reviews by area (paginated)
    public PagedResponse<ReviewResponse> getReviewsByArea(String areaId, int page,
                                                          int size, String sortBy) {
        Pageable pageable = createPageable(page, size, sortBy);
        Page<Review> reviewsPage = reviewRepository.findByAreaIdAndIsActive(
                areaId, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ReviewResponse> content = reviewsPage.getContent().stream()
                .map(review -> ReviewResponse.fromReview(review, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, reviewsPage.getTotalElements());
    }

    // Get reviews by area and category
    public PagedResponse<ReviewResponse> getReviewsByAreaAndCategory(
            String areaId, ReviewCategory category, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Review> reviewsPage = reviewRepository.findByAreaIdAndCategoryAndIsActive(
                areaId, category, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ReviewResponse> content = reviewsPage.getContent().stream()
                .map(review -> ReviewResponse.fromReview(review, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, reviewsPage.getTotalElements());
    }

    // Get reviews by user
    public PagedResponse<ReviewResponse> getReviewsByUser(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Review> reviewsPage = reviewRepository.findByUserIdAndIsActive(
                userId, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ReviewResponse> content = reviewsPage.getContent().stream()
                .map(review -> ReviewResponse.fromReview(review, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, reviewsPage.getTotalElements());
    }

    // Get my reviews
    public PagedResponse<ReviewResponse> getMyReviews(int page, int size) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to view your reviews");
        }
        return getReviewsByUser(userId, page, size);
    }

    // Update review
    public ReviewResponse updateReview(String reviewId, ReviewRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to update review");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        // Check if user is the owner
        if (!review.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only update your own reviews");
        }

        // Update fields
        if (request.getRating() != null) {
            review.setRating(request.getRating());
        }
        if (request.getTitle() != null) {
            review.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            review.setDescription(request.getDescription());
        }
        if (request.getPhotos() != null) {
            review.setPhotos(request.getPhotos());
        }
        if (request.getSubCategory() != null) {
            review.setSubCategory(request.getSubCategory());
        }

        review.setUpdatedAt(LocalDateTime.now());
        Review updatedReview = reviewRepository.save(review);

        // Update area ratings
        areaService.updateAreaRatings(review.getAreaId());

        return ReviewResponse.fromReview(updatedReview, userId);
    }

    // Delete review
    public void deleteReview(String reviewId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to delete review");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        // Check if user is the owner or admin
        if (!review.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only delete your own reviews");
        }

        // Soft delete
        review.setActive(false);
        review.setUpdatedAt(LocalDateTime.now());
        reviewRepository.save(review);

        // Update area ratings
        areaService.updateAreaRatings(review.getAreaId());
    }

    // Upvote review
    public ReviewResponse upvoteReview(String reviewId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to upvote");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        // Check if already upvoted
        if (review.getUpvotedBy().contains(userId)) {
            // Remove upvote
            review.getUpvotedBy().remove(userId);
            review.setUpvotes(review.getUpvotes() - 1);
        } else {
            // Add upvote and remove downvote if exists
            review.getUpvotedBy().add(userId);
            review.setUpvotes(review.getUpvotes() + 1);

            if (review.getDownvotedBy().contains(userId)) {
                review.getDownvotedBy().remove(userId);
                review.setDownvotes(review.getDownvotes() - 1);
            }
        }

        review.setUpdatedAt(LocalDateTime.now());
        Review updatedReview = reviewRepository.save(review);

        return ReviewResponse.fromReview(updatedReview, userId);
    }

    // Downvote review
    public ReviewResponse downvoteReview(String reviewId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to downvote");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        // Check if already downvoted
        if (review.getDownvotedBy().contains(userId)) {
            // Remove downvote
            review.getDownvotedBy().remove(userId);
            review.setDownvotes(review.getDownvotes() - 1);
        } else {
            // Add downvote and remove upvote if exists
            review.getDownvotedBy().add(userId);
            review.setDownvotes(review.getDownvotes() + 1);

            if (review.getUpvotedBy().contains(userId)) {
                review.getUpvotedBy().remove(userId);
                review.setUpvotes(review.getUpvotes() - 1);
            }
        }

        review.setUpdatedAt(LocalDateTime.now());
        Review updatedReview = reviewRepository.save(review);

        return ReviewResponse.fromReview(updatedReview, userId);
    }

    // Get top reviews for area
    public List<ReviewResponse> getTopReviews(String areaId) {
        List<Review> reviews = reviewRepository.findTop5ByAreaIdAndIsActiveOrderByUpvotesDesc(
                areaId, true);

        String currentUserId = SecurityUtils.getCurrentUserId();
        return reviews.stream()
                .map(review -> ReviewResponse.fromReview(review, currentUserId))
                .collect(Collectors.toList());
    }

    // Get recent reviews
    public List<ReviewResponse> getRecentReviews() {
        List<Review> reviews = reviewRepository.findTop10ByIsActiveOrderByCreatedAtDesc(true);

        String currentUserId = SecurityUtils.getCurrentUserId();
        return reviews.stream()
                .map(review -> ReviewResponse.fromReview(review, currentUserId))
                .collect(Collectors.toList());
    }

    // Helper method to create pageable with sorting
    private Pageable createPageable(int page, int size, String sortBy) {
        Sort sort;
        switch (sortBy != null ? sortBy.toLowerCase() : "newest") {
            case "oldest":
                sort = Sort.by("createdAt").ascending();
                break;
            case "rating_high":
                sort = Sort.by("rating").descending();
                break;
            case "rating_low":
                sort = Sort.by("rating").ascending();
                break;
            case "most_upvoted":
                sort = Sort.by("upvotes").descending();
                break;
            case "newest":
            default:
                sort = Sort.by("createdAt").descending();
                break;
        }
        return PageRequest.of(page, size, sort);
    }
}