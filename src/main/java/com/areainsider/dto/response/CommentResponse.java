package com.areainsider.dto.response;

import com.areainsider.model.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {

    private String id;
    private String parentType;
    private String parentId;
    private String userId;
    private String userName;
    private String userProfileImage;
    private String text;
    private Integer upvotes;
    private boolean userHasUpvoted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Convert Comment model to CommentResponse
    public static CommentResponse fromComment(Comment comment, String currentUserId) {
        if (comment == null) return null;

        boolean hasUpvoted = currentUserId != null &&
                comment.getUpvotedBy() != null &&
                comment.getUpvotedBy().contains(currentUserId);

        return CommentResponse.builder()
                .id(comment.getId())
                .parentType(comment.getParentType())
                .parentId(comment.getParentId())
                .userId(comment.getUserId())
                .userName(comment.getUserName())
                .userProfileImage(comment.getUserProfileImage())
                .text(comment.getText())
                .upvotes(comment.getUpvotes())
                .userHasUpvoted(hasUpvoted)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    // Without current user context
    public static CommentResponse fromComment(Comment comment) {
        return fromComment(comment, null);
    }
}