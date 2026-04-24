package com.areainsider.dto.response;

import com.areainsider.enums.ComplaintCategory;
import com.areainsider.enums.ComplaintStatus;
import com.areainsider.enums.Severity;
import com.areainsider.model.Complaint;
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
public class ComplaintResponse {

    private String id;
    private String areaId;
    private String userId;
    private String userName;
    private String userProfileImage;
    private ComplaintCategory category;
    private String title;
    private String description;
    private Double latitude;
    private Double longitude;
    private String address;
    private String landmark;
    private List<String> photos;
    private Severity severity;
    private ComplaintStatus status;
    private Integer upvotes;
    private boolean upvotedByCurrentUser;
    private String adminResponse;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ComplaintResponse fromComplaint(Complaint complaint, String currentUserId) {
        boolean isUpvoted = false;
        if (currentUserId != null && complaint.getUpvotedBy() != null) {
            isUpvoted = complaint.getUpvotedBy().contains(currentUserId);
        }

        Double lat = null;
        Double lng = null;
        String addr = null;
        String land = null;

        if (complaint.getLocation() != null) {
            lat = complaint.getLocation().getLatitude();
            lng = complaint.getLocation().getLongitude();
            addr = complaint.getLocation().getAddress();
            land = complaint.getLocation().getLandmark();
        }

        return ComplaintResponse.builder()
                .id(complaint.getId())
                .areaId(complaint.getAreaId())
                .userId(complaint.getUserId())
                .userName(complaint.getUserName())
                .userProfileImage(complaint.getUserProfileImage())
                .category(complaint.getCategory())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .latitude(lat)
                .longitude(lng)
                .address(addr)
                .landmark(land)
                .photos(complaint.getPhotos())
                .severity(complaint.getSeverity())
                .status(complaint.getStatus())
                .upvotes(complaint.getUpvotes() != null ? complaint.getUpvotes() : 0)
                .upvotedByCurrentUser(isUpvoted)
                .adminResponse(complaint.getAdminResponse())
                .resolvedAt(complaint.getResolvedAt())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .build();
    }
}