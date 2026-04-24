package com.areainsider.repository;

import com.areainsider.enums.ComplaintCategory;
import com.areainsider.enums.ComplaintStatus;
import com.areainsider.model.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends MongoRepository<Complaint, String> {

    Page<Complaint> findByAreaIdAndActive(String areaId, boolean active, Pageable pageable);

    Page<Complaint> findByAreaIdAndStatusAndActive(
            String areaId, ComplaintStatus status, boolean active, Pageable pageable);

    Page<Complaint> findByAreaIdAndCategoryAndActive(
            String areaId, ComplaintCategory category, boolean active, Pageable pageable);

    Page<Complaint> findByUserIdAndActive(String userId, boolean active, Pageable pageable);

    List<Complaint> findTop5ByAreaIdAndActiveOrderByUpvotesDesc(String areaId, boolean active);

    List<Complaint> findTop10ByActiveOrderByCreatedAtDesc(boolean active);

    long countByAreaIdAndStatusAndActive(String areaId, ComplaintStatus status, boolean active);
}