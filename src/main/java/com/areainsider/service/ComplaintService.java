package com.areainsider.service;

import com.areainsider.dto.request.ComplaintRequest;
import com.areainsider.dto.response.ComplaintResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.enums.ComplaintCategory;
import com.areainsider.enums.ComplaintStatus;
import com.areainsider.exception.BadRequestException;
import com.areainsider.exception.ResourceNotFoundException;
import com.areainsider.exception.UnauthorizedException;
import com.areainsider.model.Complaint;
import com.areainsider.model.User;
import com.areainsider.repository.ComplaintRepository;
import com.areainsider.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final ComplaintRepository complaintRepository;
    private final AreaService areaService;
    private final UserService userService;

    @Autowired
    public ComplaintService(ComplaintRepository complaintRepository,
                            AreaService areaService,
                            UserService userService) {
        this.complaintRepository = complaintRepository;
        this.areaService = areaService;
        this.userService = userService;
    }

    public ComplaintResponse createComplaint(ComplaintRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to report a complaint");
        }

        if (request.getAreaId() == null || request.getAreaId().isBlank()) {
            throw new BadRequestException("Area ID is required");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BadRequestException("Title is required");
        }
        if (request.getDescription() == null || request.getDescription().isBlank()) {
            throw new BadRequestException("Description is required");
        }
        if (request.getCategory() == null) {
            throw new BadRequestException("Category is required");
        }
        if (request.getSeverity() == null) {
            throw new BadRequestException("Severity is required");
        }

        if (!areaService.areaExists(request.getAreaId())) {
            throw new ResourceNotFoundException("Area", "id", request.getAreaId());
        }

        User user = userService.getUserEntity(userId);

        Complaint.ComplaintLocation location = Complaint.ComplaintLocation.builder()
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .landmark(request.getLandmark())
                .build();

        List<String> photos = request.getPhotos() != null ? request.getPhotos() : new ArrayList<>();

        Complaint complaint = Complaint.builder()
                .areaId(request.getAreaId())
                .userId(userId)
                .userName(user.getFullName())
                .userProfileImage(user.getProfileImage())
                .category(request.getCategory())
                .title(request.getTitle())
                .description(request.getDescription())
                .location(location)
                .photos(photos)
                .severity(request.getSeverity())
                .status(ComplaintStatus.OPEN)
                .upvotes(0)
                .upvotedBy(new ArrayList<>())
                .active(true)
                .build();

        Complaint savedComplaint = complaintRepository.save(complaint);
        return ComplaintResponse.fromComplaint(savedComplaint, userId);
    }

    public ComplaintResponse getComplaintById(String complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        String currentUserId = SecurityUtils.getCurrentUserId();
        return ComplaintResponse.fromComplaint(complaint, currentUserId);
    }

    public PagedResponse<ComplaintResponse> getComplaintsByArea(String areaId, int page,
                                                                int size, String sortBy) {
        Pageable pageable = createPageable(page, size, sortBy);
        Page<Complaint> complaintsPage = complaintRepository.findByAreaIdAndActive(
                areaId, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ComplaintResponse> content = complaintsPage.getContent().stream()
                .map(c -> ComplaintResponse.fromComplaint(c, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, complaintsPage.getTotalElements());
    }

    public PagedResponse<ComplaintResponse> getComplaintsByAreaAndStatus(
            String areaId, ComplaintStatus status, int page, int size) {

        Pageable pageable = createPageable(page, size, "newest");
        Page<Complaint> complaintsPage = complaintRepository.findByAreaIdAndStatusAndActive(
                areaId, status, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ComplaintResponse> content = complaintsPage.getContent().stream()
                .map(c -> ComplaintResponse.fromComplaint(c, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, complaintsPage.getTotalElements());
    }

    public PagedResponse<ComplaintResponse> getComplaintsByAreaAndCategory(
            String areaId, ComplaintCategory category, int page, int size) {

        Pageable pageable = createPageable(page, size, "newest");
        Page<Complaint> complaintsPage = complaintRepository.findByAreaIdAndCategoryAndActive(
                areaId, category, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ComplaintResponse> content = complaintsPage.getContent().stream()
                .map(c -> ComplaintResponse.fromComplaint(c, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, complaintsPage.getTotalElements());
    }

    public PagedResponse<ComplaintResponse> getComplaintsByUser(String userId, int page, int size) {
        Pageable pageable = createPageable(page, size, "newest");
        Page<Complaint> complaintsPage = complaintRepository.findByUserIdAndActive(
                userId, true, pageable);

        String currentUserId = SecurityUtils.getCurrentUserId();
        List<ComplaintResponse> content = complaintsPage.getContent().stream()
                .map(c -> ComplaintResponse.fromComplaint(c, currentUserId))
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, complaintsPage.getTotalElements());
    }

    public PagedResponse<ComplaintResponse> getMyComplaints(int page, int size) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to view your complaints");
        }
        return getComplaintsByUser(userId, page, size);
    }

    public ComplaintResponse updateComplaint(String complaintId, ComplaintRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to update complaint");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (!complaint.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only update your own complaints");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            complaint.setTitle(request.getTitle());
        }
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            complaint.setDescription(request.getDescription());
        }
        if (request.getPhotos() != null) {
            complaint.setPhotos(request.getPhotos());
        }
        if (request.getSeverity() != null) {
            complaint.setSeverity(request.getSeverity());
        }
        if (request.getCategory() != null) {
            complaint.setCategory(request.getCategory());
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);
        return ComplaintResponse.fromComplaint(updatedComplaint, userId);
    }

    public void deleteComplaint(String complaintId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to delete complaint");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (!complaint.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only delete your own complaints");
        }

        complaint.setActive(false);
        complaintRepository.save(complaint);
    }

    public ComplaintResponse upvoteComplaint(String complaintId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to upvote");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (complaint.getUpvotedBy() == null) {
            complaint.setUpvotedBy(new ArrayList<>());
        }
        if (complaint.getUpvotes() == null) {
            complaint.setUpvotes(0);
        }

        if (complaint.getUpvotedBy().contains(userId)) {
            complaint.getUpvotedBy().remove(userId);
            complaint.setUpvotes(Math.max(0, complaint.getUpvotes() - 1));
        } else {
            complaint.getUpvotedBy().add(userId);
            complaint.setUpvotes(complaint.getUpvotes() + 1);
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);
        return ComplaintResponse.fromComplaint(updatedComplaint, userId);
    }

    public ComplaintResponse updateComplaintStatus(String complaintId,
                                                   ComplaintStatus status,
                                                   String adminResponse) {
        if (!SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("Only admins can update complaint status");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        complaint.setStatus(status);

        if (adminResponse != null && !adminResponse.isBlank()) {
            complaint.setAdminResponse(adminResponse);
        }

        if (status == ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);

        String currentUserId = SecurityUtils.getCurrentUserId();
        return ComplaintResponse.fromComplaint(updatedComplaint, currentUserId);
    }

    public List<ComplaintResponse> getTopComplaints(String areaId) {
        List<Complaint> complaints = complaintRepository
                .findTop5ByAreaIdAndActiveOrderByUpvotesDesc(areaId, true);

        String currentUserId = SecurityUtils.getCurrentUserId();
        return complaints.stream()
                .map(c -> ComplaintResponse.fromComplaint(c, currentUserId))
                .collect(Collectors.toList());
    }

    public List<ComplaintResponse> getRecentComplaints() {
        List<Complaint> complaints = complaintRepository
                .findTop10ByActiveOrderByCreatedAtDesc(true);

        String currentUserId = SecurityUtils.getCurrentUserId();
        return complaints.stream()
                .map(c -> ComplaintResponse.fromComplaint(c, currentUserId))
                .collect(Collectors.toList());
    }

    public long getComplaintCountByStatus(String areaId, ComplaintStatus status) {
        return complaintRepository.countByAreaIdAndStatusAndActive(areaId, status, true);
    }

    private Pageable createPageable(int page, int size, String sortBy) {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > MAX_PAGE_SIZE) {
            size = DEFAULT_PAGE_SIZE;
        }

        Sort sort;
        String sortValue = (sortBy != null) ? sortBy.toLowerCase() : "newest";

        switch (sortValue) {
            case "oldest":
                sort = Sort.by("createdAt").ascending();
                break;
            case "most_upvoted":
                sort = Sort.by("upvotes").descending();
                break;
            case "severity":
                sort = Sort.by("severity").descending();
                break;
            case "newest":
            default:
                sort = Sort.by("createdAt").descending();
                break;
        }
        return PageRequest.of(page, size, sort);
    }
}