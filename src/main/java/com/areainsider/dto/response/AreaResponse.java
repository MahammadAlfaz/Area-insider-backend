package com.areainsider.dto.response;

import com.areainsider.model.Area;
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
public class AreaResponse {

    private String id;
    private String name;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private CoordinatesResponse coordinates;
    private Double overallRating;
    private Integer totalReviews;
    private CategoryRatingsResponse categoryRatings;
    private HousingPricesResponse housingPrices;
    private List<String> photos;
    private String description;
    private List<String> landmarks;
    private LocalDateTime createdAt;

    // Convert Area model to AreaResponse
    public static AreaResponse fromArea(Area area) {
        if (area == null) return null;

        CoordinatesResponse coords = null;
        if (area.getCoordinates() != null) {
            coords = CoordinatesResponse.builder()
                    .latitude(area.getCoordinates().getLatitude())
                    .longitude(area.getCoordinates().getLongitude())
                    .build();
        }

        CategoryRatingsResponse catRatings = null;
        if (area.getCategoryRatings() != null) {
            catRatings = CategoryRatingsResponse.builder()
                    .infrastructure(area.getCategoryRatings().getInfrastructure())
                    .environment(area.getCategoryRatings().getEnvironment())
                    .safety(area.getCategoryRatings().getSafety())
                    .connectivity(area.getCategoryRatings().getConnectivity())
                    .amenities(area.getCategoryRatings().getAmenities())
                    .build();
        }

        HousingPricesResponse housingPrices = null;
        if (area.getHousingPrices() != null) {
            housingPrices = HousingPricesResponse.builder()
                    .oneBhkRent(mapPriceRange(area.getHousingPrices().getOneBhkRent()))
                    .twoBhkRent(mapPriceRange(area.getHousingPrices().getTwoBhkRent()))
                    .threeBhkRent(mapPriceRange(area.getHousingPrices().getThreeBhkRent()))
                    .landPerSqft(mapPriceRange(area.getHousingPrices().getLandPerSqft()))
                    .purchasePerSqft(mapPriceRange(area.getHousingPrices().getPurchasePerSqft()))
                    .build();
        }

        return AreaResponse.builder()
                .id(area.getId())
                .name(area.getName())
                .city(area.getCity())
                .state(area.getState())
                .pincode(area.getPincode())
                .country(area.getCountry())
                .coordinates(coords)
                .overallRating(area.getOverallRating())
                .totalReviews(area.getTotalReviews())
                .categoryRatings(catRatings)
                .housingPrices(housingPrices)
                .photos(area.getPhotos())
                .description(area.getDescription())
                .landmarks(area.getLandmarks())
                .createdAt(area.getCreatedAt())
                .build();
    }

    private static PriceRangeResponse mapPriceRange(Area.PriceRange priceRange) {
        if (priceRange == null) return null;
        return PriceRangeResponse.builder()
                .min(priceRange.getMin())
                .max(priceRange.getMax())
                .average(priceRange.getAverage())
                .build();
    }

    // Embedded response classes
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CoordinatesResponse {
        private Double latitude;
        private Double longitude;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryRatingsResponse {
        private Double infrastructure;
        private Double environment;
        private Double safety;
        private Double connectivity;
        private Double amenities;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HousingPricesResponse {
        private PriceRangeResponse oneBhkRent;
        private PriceRangeResponse twoBhkRent;
        private PriceRangeResponse threeBhkRent;
        private PriceRangeResponse landPerSqft;
        private PriceRangeResponse purchasePerSqft;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PriceRangeResponse {
        private Double min;
        private Double max;
        private Double average;
    }
}