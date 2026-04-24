package com.areainsider.model;

import com.areainsider.enums.ReviewCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    private String id;

    @Indexed
    private String areaId;

    @Indexed
    private String userId;

    private String userName;

    private String userProfileImage;

    private ReviewCategory category;

    private String subCategory;

    // Rating 1-5
    private Integer rating;

    private String title;

    private String description;

    // Photos attached to review
    @Builder.Default
    private List<String> photos = new ArrayList<>();

    // Upvote/Downvote tracking
    @Builder.Default
    private Integer upvotes = 0;

    @Builder.Default
    private Integer downvotes = 0;

    @Builder.Default
    private List<String> upvotedBy = new ArrayList<>();

    @Builder.Default
    private List<String> downvotedBy = new ArrayList<>();

    // Is this review verified by admin
    private boolean isVerified;

    // Is this review active/visible
    @Builder.Default
    private boolean isActive = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}