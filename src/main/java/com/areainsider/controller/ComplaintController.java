package com.areainsider.controller;

import com.areainsider.dto.request.ComplaintRequest;
import com.areainsider.dto.response.ApiResponse;
import com.areainsider.dto.response.ComplaintResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.enums.ComplaintCategory;
import com.areainsider.enums.ComplaintStatus;
import com.areainsider.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/complaints")
@Tag(name = "Complaints", description = "Area complaint management APIs")
public class ComplaintController {

    private final ComplaintService complaintService;

    @Autowired
    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    @Operation(summary = "Create complaint", description = "Report a new complaint for an area")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ComplaintResponse>> createComplaint(
            @Valid @RequestBody ComplaintRequest request) {

        ComplaintResponse complaintResponse = complaintService.createComplaint(request);

        return new ResponseEntity<>(
                ApiResponse.success(complaintResponse, "Complaint reported successfully"),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{complaintId}")
    @Operation(summary = "Get complaint by ID", description = "Get complaint details by ID")
    public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaintById(
            @PathVariable String complaintId) {

        ComplaintResponse complaintResponse = complaintService.getComplaintById(complaintId);

        return ResponseEntity.ok(
                ApiResponse.success(complaintResponse, "Complaint retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}")
    @Operation(summary = "Get complaints by area", description = "Get all complaints for an area")
    public ResponseEntity<ApiResponse<PagedResponse<ComplaintResponse>>> getComplaintsByArea(
            @PathVariable String areaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sortBy) {

        PagedResponse<ComplaintResponse> complaints = complaintService.getComplaintsByArea(
                areaId, page, size, sortBy);

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Complaints retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}/status/{status}")
    @Operation(summary = "Get complaints by status", description = "Get complaints for an area by status")
    public ResponseEntity<ApiResponse<PagedResponse<ComplaintResponse>>> getComplaintsByAreaAndStatus(
            @PathVariable String areaId,
            @PathVariable ComplaintStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ComplaintResponse> complaints = complaintService.getComplaintsByAreaAndStatus(
                areaId, status, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Complaints retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}/category/{category}")
    @Operation(summary = "Get complaints by category", description = "Get complaints for an area by category")
    public ResponseEntity<ApiResponse<PagedResponse<ComplaintResponse>>> getComplaintsByAreaAndCategory(
            @PathVariable String areaId,
            @PathVariable ComplaintCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ComplaintResponse> complaints = complaintService.getComplaintsByAreaAndCategory(
                areaId, category, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Complaints retrieved successfully")
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get complaints by user", description = "Get all complaints by a user")
    public ResponseEntity<ApiResponse<PagedResponse<ComplaintResponse>>> getComplaintsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ComplaintResponse> complaints = complaintService.getComplaintsByUser(
                userId, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Complaints retrieved successfully")
        );
    }

    @GetMapping("/my-complaints")
    @Operation(summary = "Get my complaints", description = "Get current user's complaints")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PagedResponse<ComplaintResponse>>> getMyComplaints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ComplaintResponse> complaints = complaintService.getMyComplaints(page, size);

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Complaints retrieved successfully")
        );
    }

    @PutMapping("/{complaintId}")
    @Operation(summary = "Update complaint", description = "Update an existing complaint")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updateComplaint(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintRequest request) {

        ComplaintResponse complaintResponse = complaintService.updateComplaint(complaintId, request);

        return ResponseEntity.ok(
                ApiResponse.success(complaintResponse, "Complaint updated successfully")
        );
    }

    @DeleteMapping("/{complaintId}")
    @Operation(summary = "Delete complaint", description = "Delete a complaint")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<String>> deleteComplaint(
            @PathVariable String complaintId) {

        complaintService.deleteComplaint(complaintId);

        return ResponseEntity.ok(
                ApiResponse.success("Complaint deleted successfully")
        );
    }

    @PostMapping("/{complaintId}/upvote")
    @Operation(summary = "Upvote complaint", description = "Upvote or remove upvote from a complaint")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ComplaintResponse>> upvoteComplaint(
            @PathVariable String complaintId) {

        ComplaintResponse complaintResponse = complaintService.upvoteComplaint(complaintId);

        return ResponseEntity.ok(
                ApiResponse.success(complaintResponse, "Vote updated successfully")
        );
    }

    @PatchMapping("/{complaintId}/status")
    @Operation(summary = "Update complaint status", description = "Update complaint status (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updateComplaintStatus(
            @PathVariable String complaintId,
            @RequestBody Map<String, String> request) {

        ComplaintStatus status = ComplaintStatus.valueOf(request.get("status"));
        String adminResponse = request.get("adminResponse");

        ComplaintResponse complaintResponse = complaintService.updateComplaintStatus(
                complaintId, status, adminResponse);

        return ResponseEntity.ok(
                ApiResponse.success(complaintResponse, "Complaint status updated successfully")
        );
    }

    @GetMapping("/area/{areaId}/top")
    @Operation(summary = "Get top complaints", description = "Get top 5 most upvoted complaints for an area")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getTopComplaints(
            @PathVariable String areaId) {

        List<ComplaintResponse> complaints = complaintService.getTopComplaints(areaId);

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Top complaints retrieved successfully")
        );
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent complaints", description = "Get 10 most recent complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getRecentComplaints() {

        List<ComplaintResponse> complaints = complaintService.getRecentComplaints();

        return ResponseEntity.ok(
                ApiResponse.success(complaints, "Recent complaints retrieved successfully")
        );
    }
}