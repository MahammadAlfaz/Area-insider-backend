package com.areainsider.model;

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

@Document(collection = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {

    @Id
    private String id;

    // What this comment is on: REVIEW, COMPLAINT, LISTING
    private String parentType;

    // ID of the review/complaint/listing
    @Indexed
    private String parentId;

    // User who made the comment
    @Indexed
    private String userId;

    private String userName;

    private String userProfileImage;

    private String text;

    // Upvotes for helpful comments
    @Builder.Default
    private Integer upvotes = 0;

    @Builder.Default
    private List<String> upvotedBy = new ArrayList<>();

    // Is comment active/visible
    @Builder.Default
    private boolean isActive = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}