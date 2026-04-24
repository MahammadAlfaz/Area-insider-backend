package com.areainsider.model;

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
import java.util.List;

@Document(collection = "areas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Area {

    @Id
    private String id;

    @Indexed
    private String name;

    private String city;

    private String state;

    private String pincode;

    private String country;

    private Coordinates coordinates;

    @Builder.Default
    private Double overallRating = 0.0;

    @Builder.Default
    private Integer totalReviews = 0;

    private CategoryRatings categoryRatings;

    private HousingPrices housingPrices;

    private List<String> photos;

    private String description;

    private List<String> landmarks;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Embedded class for coordinates
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Coordinates {
        private Double latitude;
        private Double longitude;
    }

    // Embedded class for category ratings
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryRatings {
        private Double infrastructure;
        private Double environment;
        private Double safety;
        private Double connectivity;
        private Double amenities;
    }

    // Embedded class for housing prices
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HousingPrices {
        private PriceRange oneBhkRent;
        private PriceRange twoBhkRent;
        private PriceRange threeBhkRent;
        private PriceRange landPerSqft;
        private PriceRange purchasePerSqft;
    }

    // Embedded class for price range
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PriceRange {
        private Double min;
        private Double max;
        private Double average;
    }
}