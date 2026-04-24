package com.areainsider.model;

import com.areainsider.enums.ListingType;
import com.areainsider.enums.PropertyType;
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

@Document(collection = "housing_listings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingListing {

    @Id
    private String id;

    @Indexed
    private String areaId;

    @Indexed
    private String userId;

    private String userName;

    private String userPhone;

    private ListingType listingType;

    private PropertyType propertyType;

    private String title;

    private String description;

    // Price details
    private Double price;

    private Double deposit;

    private Double maintenanceCharges;

    // Property details
    private Double areaSqft;

    private Integer bedrooms;

    private Integer bathrooms;

    private Integer floor;

    private Integer totalFloors;

    private String furnishing;

    // Amenities
    @Builder.Default
    private List<String> amenities = new ArrayList<>();

    // Photos
    @Builder.Default
    private List<String> photos = new ArrayList<>();

    // Location
    private PropertyLocation location;

    // Contact details
    private String contactName;

    private String contactPhone;

    private String contactEmail;

    // Availability
    @Builder.Default
    private boolean isAvailable = true;

    private LocalDateTime availableFrom;

    // View count
    @Builder.Default
    private Integer viewCount = 0;

    // Is listing active
    @Builder.Default
    private boolean isActive = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Embedded class for property location
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PropertyLocation {
        private Double latitude;
        private Double longitude;
        private String address;
        private String landmark;
    }
}