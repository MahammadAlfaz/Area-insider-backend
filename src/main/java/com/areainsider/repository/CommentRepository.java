package com.areainsider.repository;

import com.areainsider.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {

    // Find comments by parent (review, complaint, or listing)
    List<Comment> findByParentTypeAndParentId(String parentType, String parentId);

    // Find comments by parent (paginated)
    Page<Comment> findByParentTypeAndParentIdAndIsActive(
            String parentType,
            String parentId,
            boolean isActive,
            Pageable pageable
    );

    // Find comments by user
    List<Comment> findByUserId(String userId);

    // Find comments by user (paginated)
    Page<Comment> findByUserIdAndIsActive(String userId, boolean isActive, Pageable pageable);

    // Find comments ordered by upvotes
    Page<Comment> findByParentTypeAndParentIdAndIsActiveOrderByUpvotesDesc(
            String parentType,
            String parentId,
            boolean isActive,
            Pageable pageable
    );

    // Find comments ordered by newest
    Page<Comment> findByParentTypeAndParentIdAndIsActiveOrderByCreatedAtDesc(
            String parentType,
            String parentId,
            boolean isActive,
            Pageable pageable
    );

    // Count comments by parent
    long countByParentTypeAndParentIdAndIsActive(
            String parentType,
            String parentId,
            boolean isActive
    );

    // Count comments by user
    long countByUserIdAndIsActive(String userId, boolean isActive);

    // Delete all comments for a parent (when review/complaint is deleted)
    void deleteByParentTypeAndParentId(String parentType, String parentId);

    // Find recent comments for a parent
    List<Comment> findTop5ByParentTypeAndParentIdAndIsActiveOrderByCreatedAtDesc(
            String parentType,
            String parentId,
            boolean isActive
    );
}