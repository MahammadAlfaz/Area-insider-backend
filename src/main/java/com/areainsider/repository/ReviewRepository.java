package com.areainsider.repository;

import com.areainsider.enums.ReviewCategory;
import com.areainsider.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {

    // Find reviews by area ID
    List<Review> findByAreaId(String areaId);

    // Find reviews by area ID (paginated)
    Page<Review> findByAreaIdAndIsActive(String areaId, boolean isActive, Pageable pageable);

    // Find reviews by user ID
    List<Review> findByUserId(String userId);

    // Find reviews by user ID (paginated)
    Page<Review> findByUserIdAndIsActive(String userId, boolean isActive, Pageable pageable);

    // Find reviews by area and category
    Page<Review> findByAreaIdAndCategoryAndIsActive(
            String areaId,
            ReviewCategory category,
            boolean isActive,
            Pageable pageable
    );

    // Find reviews by area ID ordered by upvotes
    Page<Review> findByAreaIdAndIsActiveOrderByUpvotesDesc(
            String areaId,
            boolean isActive,
            Pageable pageable
    );

    // Find reviews by area ID ordered by newest
    Page<Review> findByAreaIdAndIsActiveOrderByCreatedAtDesc(
            String areaId,
            boolean isActive,
            Pageable pageable
    );

    // Count reviews by area
    long countByAreaIdAndIsActive(String areaId, boolean isActive);

    // Count reviews by user
    long countByUserIdAndIsActive(String userId, boolean isActive);

    // Check if user already reviewed an area with same category
    boolean existsByAreaIdAndUserIdAndCategory(
            String areaId,
            String userId,
            ReviewCategory category
    );

    // Calculate average rating for an area
    @Aggregation(pipeline = {
            "{ $match: { 'areaId': ?0, 'isActive': true } }",
            "{ $group: { _id: null, avgRating: { $avg: '$rating' } } }"
    })
    Double calculateAverageRating(String areaId);

    // Calculate average rating by category for an area
    @Aggregation(pipeline = {
            "{ $match: { 'areaId': ?0, 'category': ?1, 'isActive': true } }",
            "{ $group: { _id: null, avgRating: { $avg: '$rating' } } }"
    })
    Double calculateAverageRatingByCategory(String areaId, String category);

    // Find top reviews (most upvoted)
    List<Review> findTop5ByAreaIdAndIsActiveOrderByUpvotesDesc(String areaId, boolean isActive);

    // Find recent reviews
    List<Review> findTop10ByIsActiveOrderByCreatedAtDesc(boolean isActive);

    // Search reviews by keyword in title or description
    @Query("{ 'areaId': ?0, 'isActive': true, $or: [ " +
            "{ 'title': { $regex: ?1, $options: 'i' } }, " +
            "{ 'description': { $regex: ?1, $options: 'i' } } " +
            "] }")
    Page<Review> searchReviews(String areaId, String keyword, Pageable pageable);
}