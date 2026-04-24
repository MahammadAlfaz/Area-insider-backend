package com.areainsider.dto.request;

import com.areainsider.enums.ListingType;
import com.areainsider.enums.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class ListingRequest {

    @NotBlank(message = "Area ID is required")
    private String areaId;

    @NotNull(message = "Listing type is required")
    private ListingType listingType;

    @NotNull(message = "Property type is required")
    private PropertyType propertyType;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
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

    // Location
    private Double latitude;
    private Double longitude;
    private String address;
    private String landmark;

    // Contact
    @NotBlank(message = "Contact name is required")
    private String contactName;

    @NotBlank(message = "Contact phone is required")
    private String contactPhone;

    private String contactEmail;

    private LocalDateTime availableFrom;
}