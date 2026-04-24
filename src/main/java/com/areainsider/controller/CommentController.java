package com.areainsider.controller;

import com.areainsider.dto.request.CommentRequest;
import com.areainsider.dto.response.ApiResponse;
import com.areainsider.dto.response.CommentResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.service.CommentService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@Tag(name = "Comments", description = "Comment management APIs")
public class CommentController {

    private final CommentService commentService;

    @Autowired
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @Operation(summary = "Create comment", description = "Add a new comment")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @Valid @RequestBody CommentRequest request) {

        CommentResponse commentResponse = commentService.createComment(request);

        return new ResponseEntity<>(
                ApiResponse.success(commentResponse, "Comment added successfully"),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{commentId}")
    @Operation(summary = "Get comment by ID", description = "Get comment details by ID")
    public ResponseEntity<ApiResponse<CommentResponse>> getCommentById(
            @PathVariable String commentId) {

        CommentResponse commentResponse = commentService.getCommentById(commentId);

        return ResponseEntity.ok(
                ApiResponse.success(commentResponse, "Comment retrieved successfully")
        );
    }

    @GetMapping("/{parentType}/{parentId}")
    @Operation(summary = "Get comments by parent", description = "Get all comments for a review/complaint/listing")
    public ResponseEntity<ApiResponse<PagedResponse<CommentResponse>>> getCommentsByParent(
            @PathVariable String parentType,
            @PathVariable String parentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sortBy) {

        PagedResponse<CommentResponse> comments = commentService.getCommentsByParent(
                parentType, parentId, page, size, sortBy);

        return ResponseEntity.ok(
                ApiResponse.success(comments, "Comments retrieved successfully")
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get comments by user", description = "Get all comments by a user")
    public ResponseEntity<ApiResponse<PagedResponse<CommentResponse>>> getCommentsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<CommentResponse> comments = commentService.getCommentsByUser(
                userId, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(comments, "Comments retrieved successfully")
        );
    }

    @PutMapping("/{commentId}")
    @Operation(summary = "Update comment", description = "Update an existing comment")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable String commentId,
            @RequestBody Map<String, String> request) {

        String text = request.get("text");
        CommentResponse commentResponse = commentService.updateComment(commentId, text);

        return ResponseEntity.ok(
                ApiResponse.success(commentResponse, "Comment updated successfully")
        );
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Delete comment", description = "Delete a comment")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<String>> deleteComment(
            @PathVariable String commentId) {

        commentService.deleteComment(commentId);

        return ResponseEntity.ok(
                ApiResponse.success("Comment deleted successfully")
        );
    }

    @PostMapping("/{commentId}/upvote")
    @Operation(summary = "Upvote comment", description = "Upvote or remove upvote from a comment")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<CommentResponse>> upvoteComment(
            @PathVariable String commentId) {

        CommentResponse commentResponse = commentService.upvoteComment(commentId);

        return ResponseEntity.ok(
                ApiResponse.success(commentResponse, "Vote updated successfully")
        );
    }

    @GetMapping("/{parentType}/{parentId}/count")
    @Operation(summary = "Get comment count", description = "Get total comment count for a parent")
    public ResponseEntity<ApiResponse<Long>> getCommentCount(
            @PathVariable String parentType,
            @PathVariable String parentId) {

        long count = commentService.getCommentCount(parentType, parentId);

        return ResponseEntity.ok(
                ApiResponse.success(count, "Comment count retrieved successfully")
        );
    }

    @GetMapping("/{parentType}/{parentId}/recent")
    @Operation(summary = "Get recent comments", description = "Get 5 most recent comments for a parent")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getRecentComments(
            @PathVariable String parentType,
            @PathVariable String parentId) {

        List<CommentResponse> comments = commentService.getRecentComments(parentType, parentId);

        return ResponseEntity.ok(
                ApiResponse.success(comments, "Recent comments retrieved successfully")
        );
    }
}