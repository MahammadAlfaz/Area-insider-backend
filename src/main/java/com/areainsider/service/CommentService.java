package com.areainsider.service;

import com.areainsider.dto.request.CommentRequest;
import com.areainsider.dto.response.CommentResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.exception.BadRequestException;
import com.areainsider.exception.ResourceNotFoundException;
import com.areainsider.exception.UnauthorizedException;
import com.areainsider.model.Comment;
import com.areainsider.model.User;
import com.areainsider.repository.CommentRepository;
import com.areainsider.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserService userService;

    private static final List<String> VALID_PARENT_TYPES = Arrays.asList(
            "REVIEW", "COMPLAINT", "LISTING"
    );

    @Autowired
    public CommentService(CommentRepository commentRepository,
                          UserService userService) {
        this.commentRepository = commentRepository;
        this.userService = userService;
    }

    // Create new comment
    public CommentResponse createComment(CommentRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to add a comment");
        }

        // Validate parent type
        if (!VALID_PARENT_TYPES.contains(request.getParentType().toUpperCase())) {
            throw new BadRequestException("Invalid parent type. Must be REVIEW, COMPLAINT, or LISTING");
        }

        // Get user details
        User user = userService.getUserEntity(userId);

        // Create comment
        Comment comment = Comment.builder()
                .parentType(request.getParentType().toUpperCase())
                .parentId(request.getParentId())
                .userId(userId)
                .userName(user.getFullName())
                .userProfileImage(user.getProfileImage())
                .text(request.getText())
                .upvotes(0)
                .isActive(true)
                .build();

        Comment savedComment = commentRepository.save(comment);
        return CommentResponse.fromComment(savedComment, userId);
    }

    // Get comment by ID
    public CommentResponse getCommentById(String commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        String currentUserId = SecurityUtils.getCurrentUserId();
        return CommentResponse.fromComment(comment, currentUserId);
    }

    // Get comments by parent (review, complaint, or listing)
    public PagedResponse<CommentResponse> getCommentsByParent(
            String parentType, String parentId, int page, int size, String sortBy) {

        Pageable pageable = createPageable(page, size, sortBy);
        Page<Comment> commentsPage = commentRepository
                .findByParentTypeAndParentIdAndIsActive(
                        parentType.toUpperCase(), parentId, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<CommentResponse> content = commentsPage.getContent().stream()
                .map(comment -> CommentResponse.fromComment(comment, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, commentsPage.getTotalElements());
    }

    // Get comments by user
    public PagedResponse<CommentResponse> getCommentsByUser(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Comment> commentsPage = commentRepository
                .findByUserIdAndIsActive(userId, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<CommentResponse> content = commentsPage.getContent().stream()
                .map(comment -> CommentResponse.fromComment(comment, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, commentsPage.getTotalElements());
    }

    // Update comment
    public CommentResponse updateComment(String commentId, String text) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to update comment");
        }

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        // Check if user is the owner
        if (!comment.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only update your own comments");
        }

        comment.setText(text);
        comment.setUpdatedAt(LocalDateTime.now());
        Comment updatedComment = commentRepository.save(comment);

        return CommentResponse.fromComment(updatedComment, userId);
    }

    // Delete comment
    public void deleteComment(String commentId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to delete comment");
        }

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        // Check if user is the owner or admin
        if (!comment.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only delete your own comments");
        }

        // Soft delete
        comment.setActive(false);
        comment.setUpdatedAt(LocalDateTime.now());
        commentRepository.save(comment);
    }

    // Upvote comment
    public CommentResponse upvoteComment(String commentId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to upvote");
        }

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        // Toggle upvote
        if (comment.getUpvotedBy().contains(userId)) {
            comment.getUpvotedBy().remove(userId);
            comment.setUpvotes(comment.getUpvotes() - 1);
        } else {
            comment.getUpvotedBy().add(userId);
            comment.setUpvotes(comment.getUpvotes() + 1);
        }

        comment.setUpdatedAt(LocalDateTime.now());
        Comment updatedComment = commentRepository.save(comment);

        return CommentResponse.fromComment(updatedComment, userId);
    }

    // Get comment count for a parent
    public long getCommentCount(String parentType, String parentId) {
        return commentRepository.countByParentTypeAndParentIdAndIsActive(
                parentType.toUpperCase(), parentId, true);
    }

    // Get recent comments for a parent
    public List<CommentResponse> getRecentComments(String parentType, String parentId) {
        List<Comment> comments = commentRepository
                .findTop5ByParentTypeAndParentIdAndIsActiveOrderByCreatedAtDesc(
                        parentType.toUpperCase(), parentId, true);

        String currentUserId = SecurityUtils.getCurrentUserId();
        return comments.stream()
                .map(comment -> CommentResponse.fromComment(comment, currentUserId))
                .collect(Collectors.toList());
    }

    // Helper method to create pageable with sorting
    private Pageable createPageable(int page, int size, String sortBy) {
        Sort sort;
        switch (sortBy != null ? sortBy.toLowerCase() : "newest") {
            case "oldest":
                sort = Sort.by("createdAt").ascending();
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