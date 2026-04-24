package com.areainsider.dto.response;

import com.areainsider.enums.ListingType;
import com.areainsider.enums.PropertyType;
import com.areainsider.model.HousingListing;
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
public class ListingResponse {

    private String id;
    private String areaId;
    private String userId;
    private String userName;
    private ListingType listingType;
    private PropertyType propertyType;
    private String title;
    private String description;
    private Double price;
    private Double deposit;
    private Double maintenanceCharges;
    private Double areaSqft;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer floor;
    private Integer totalFloors;
    private String furnishing;
    private List<String> amenities;
    private List<String> photos;
    private LocationResponse location;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private boolean isAvailable;
    private LocalDateTime availableFrom;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Convert HousingListing model to ListingResponse
    public static ListingResponse fromListing(HousingListing listing) {
        if (listing == null) return null;

        LocationResponse location = null;
        if (listing.getLocation() != null) {
            location = LocationResponse.builder()
                    .latitude(listing.getLocation().getLatitude())
                    .longitude(listing.getLocation().getLongitude())
                    .address(listing.getLocation().getAddress())
                    .landmark(listing.getLocation().getLandmark())
                    .build();
        }

        return ListingResponse.builder()
                .id(listing.getId())
                .areaId(listing.getAreaId())
                .userId(listing.getUserId())
                .userName(listing.getUserName())
                .listingType(listing.getListingType())
                .propertyType(listing.getPropertyType())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .price(listing.getPrice())
                .deposit(listing.getDeposit())
                .maintenanceCharges(listing.getMaintenanceCharges())
                .areaSqft(listing.getAreaSqft())
                .bedrooms(listing.getBedrooms())
                .bathrooms(listing.getBathrooms())
                .floor(listing.getFloor())
                .totalFloors(listing.getTotalFloors())
                .furnishing(listing.getFurnishing())
                .amenities(listing.getAmenities())
                .photos(listing.getPhotos())
                .location(location)
                .contactName(listing.getContactName())
                .contactPhone(listing.getContactPhone())
                .contactEmail(listing.getContactEmail())
                .isAvailable(listing.isAvailable())
                .availableFrom(listing.getAvailableFrom())
                .viewCount(listing.getViewCount())
                .createdAt(listing.getCreatedAt())
                .updatedAt(listing.getUpdatedAt())
                .build();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LocationResponse {
        private Double latitude;
        private Double longitude;
        private String address;
        private String landmark;
    }
}