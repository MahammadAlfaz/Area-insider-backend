package com.areainsider.dto.response;

import com.areainsider.enums.ReviewCategory;
import com.areainsider.model.Review;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private String id;
    private String areaId;
    private String userId;
    private String userName;
    private String userProfileImage;
    private ReviewCategory category;
    private String subCategory;
    private Integer rating;
    private String title;
    private String description;
    private List<String> photos;
    private Integer upvotes;
    private Integer downvotes;
    private boolean isVerified;
    private boolean userHasUpvoted;
    private boolean userHasDownvoted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Convert Review model to ReviewResponse
    public static ReviewResponse fromReview(Review review, String currentUserId) {
        if (review == null) return null;

        boolean hasUpvoted = currentUserId != null &&
                review.getUpvotedBy() != null &&
                review.getUpvotedBy().contains(currentUserId);

        boolean hasDownvoted = currentUserId != null &&
                review.getDownvotedBy() != null &&
                review.getDownvotedBy().contains(currentUserId);

        return ReviewResponse.builder()
                .id(review.getId())
                .areaId(review.getAreaId())
                .userId(review.getUserId())
                .userName(review.getUserName())
                .userProfileImage(review.getUserProfileImage())
                .category(review.getCategory())
                .subCategory(review.getSubCategory())
                .rating(review.getRating())
                .title(review.getTitle())
                .description(review.getDescription())
                .photos(review.getPhotos())
                .upvotes(review.getUpvotes())
                .downvotes(review.getDownvotes())
                .isVerified(review.isVerified())
                .userHasUpvoted(hasUpvoted)
                .userHasDownvoted(hasDownvoted)
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    // Without current user context
    public static ReviewResponse fromReview(Review review) {
        return fromReview(review, null);
    }
}