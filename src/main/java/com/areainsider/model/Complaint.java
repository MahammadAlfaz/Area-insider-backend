package com.areainsider.model;

import com.areainsider.enums.ComplaintCategory;
import com.areainsider.enums.ComplaintStatus;
import com.areainsider.enums.Severity;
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

@Document(collection = "complaints")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complaint {

    @Id
    private String id;

    @Indexed
    private String areaId;

    @Indexed
    private String userId;

    private String userName;

    private String userProfileImage;

    private ComplaintCategory category;

    private String title;

    private String description;

    private ComplaintLocation location;

    @Builder.Default
    private List<String> photos = new ArrayList<>();

    private Severity severity;

    @Builder.Default
    private ComplaintStatus status = ComplaintStatus.OPEN;

    @Builder.Default
    private Integer upvotes = 0;

    @Builder.Default
    private List<String> upvotedBy = new ArrayList<>();

    private String adminResponse;

    private LocalDateTime resolvedAt;

    @Builder.Default
    private boolean active = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplaintLocation {
        private Double latitude;
        private Double longitude;
        private String address;
        private String landmark;
    }
}