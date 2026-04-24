package com.areainsider.service;

import com.areainsider.dto.request.AreaRequest;
import com.areainsider.dto.response.AreaResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.exception.BadRequestException;
import com.areainsider.exception.ResourceNotFoundException;
import com.areainsider.model.Area;
import com.areainsider.repository.AreaRepository;
import com.areainsider.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AreaService {

    private final AreaRepository areaRepository;
    private final ReviewRepository reviewRepository;

    @Autowired
    public AreaService(AreaRepository areaRepository,
                       ReviewRepository reviewRepository) {
        this.areaRepository = areaRepository;
        this.reviewRepository = reviewRepository;
    }

    // Create new area
    public AreaResponse createArea(AreaRequest request) {
        // Check if area already exists
        if (areaRepository.existsByNameIgnoreCaseAndCityIgnoreCase(
                request.getName(), request.getCity())) {
            throw new BadRequestException("Area already exists in this city");
        }

        // Create coordinates
        Area.Coordinates coordinates = Area.Coordinates.builder()
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        // Create area
        Area area = Area.builder()
                .name(request.getName())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .country(request.getCountry() != null ? request.getCountry() : "India")
                .coordinates(coordinates)
                .description(request.getDescription())
                .landmarks(request.getLandmarks())
                .photos(request.getPhotos())
                .overallRating(0.0)
                .totalReviews(0)
                .build();

        Area savedArea = areaRepository.save(area);
        return AreaResponse.fromArea(savedArea);
    }

    // Get area by ID
    public AreaResponse getAreaById(String areaId) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Area", "id", areaId));
        return AreaResponse.fromArea(area);
    }

    // Get all areas (paginated)
    public PagedResponse<AreaResponse> getAllAreas(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Area> areasPage = areaRepository.findAll(pageable);

        List<AreaResponse> content = areasPage.getContent().stream()
                .map(AreaResponse::fromArea)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, areasPage.getTotalElements());
    }

    // Search areas by keyword
    public PagedResponse<AreaResponse> searchAreas(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Area> areasPage = areaRepository.searchAreas(keyword, pageable);

        List<AreaResponse> content = areasPage.getContent().stream()
                .map(AreaResponse::fromArea)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, areasPage.getTotalElements());
    }

    // Get areas by city
    public PagedResponse<AreaResponse> getAreasByCity(String city, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Area> areasPage = areaRepository.findByCity(city, pageable);

        List<AreaResponse> content = areasPage.getContent().stream()
                .map(AreaResponse::fromArea)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, areasPage.getTotalElements());
    }

    // Get nearby areas
    public List<AreaResponse> getNearbyAreas(Double latitude, Double longitude,
                                             Double radiusKm) {
        // Calculate bounding box (approximate)
        double latDiff = radiusKm / 111.0; // 1 degree latitude ~ 111 km
        double lngDiff = radiusKm / (111.0 * Math.cos(Math.toRadians(latitude)));

        double minLat = latitude - latDiff;
        double maxLat = latitude + latDiff;
        double minLng = longitude - lngDiff;
        double maxLng = longitude + lngDiff;

        List<Area> areas = areaRepository.findNearbyAreas(minLat, maxLat, minLng, maxLng);

        return areas.stream()
                .map(AreaResponse::fromArea)
                .collect(Collectors.toList());
    }

    // Get top rated areas
    public List<AreaResponse> getTopRatedAreas() {
        List<Area> areas = areaRepository.findTop10ByOrderByOverallRatingDesc();
        return areas.stream()
                .map(AreaResponse::fromArea)
                .collect(Collectors.toList());
    }

    // Get most reviewed areas
    public List<AreaResponse> getMostReviewedAreas() {
        List<Area> areas = areaRepository.findTop10ByOrderByTotalReviewsDesc();
        return areas.stream()
                .map(AreaResponse::fromArea)
                .collect(Collectors.toList());
    }

    // Update area ratings (called after new review)
    public void updateAreaRatings(String areaId) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Area", "id", areaId));

        // Calculate overall average rating
        Double avgRating = reviewRepository.calculateAverageRating(areaId);
        if (avgRating != null) {
            area.setOverallRating(Math.round(avgRating * 10.0) / 10.0);
        }

        // Count total reviews
        long totalReviews = reviewRepository.countByAreaIdAndIsActive(areaId, true);
        area.setTotalReviews((int) totalReviews);

        // Calculate category-wise ratings
        Area.CategoryRatings categoryRatings = Area.CategoryRatings.builder()
                .infrastructure(calculateCategoryRating(areaId, "INFRASTRUCTURE"))
                .environment(calculateCategoryRating(areaId, "ENVIRONMENT"))
                .safety(calculateCategoryRating(areaId, "SAFETY"))
                .connectivity(calculateCategoryRating(areaId, "CONNECTIVITY"))
                .amenities(calculateCategoryRating(areaId, "AMENITIES"))
                .build();
        area.setCategoryRatings(categoryRatings);


        areaRepository.save(area);
    }

    // Calculate rating for a specific category
    private Double calculateCategoryRating(String areaId, String category) {
        Double rating = reviewRepository.calculateAverageRatingByCategory(areaId, category);
        if (rating != null) {
            return Math.round(rating * 10.0) / 10.0;
        }
        return null;
    }

    // Update area (admin only)
    public AreaResponse updateArea(String areaId, AreaRequest request) {
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Area", "id", areaId));

        if (request.getName() != null) {
            area.setName(request.getName());
        }
        if (request.getCity() != null) {
            area.setCity(request.getCity());
        }
        if (request.getState() != null) {
            area.setState(request.getState());
        }
        if (request.getPincode() != null) {
            area.setPincode(request.getPincode());
        }
        if (request.getDescription() != null) {
            area.setDescription(request.getDescription());
        }
        if (request.getLandmarks() != null) {
            area.setLandmarks(request.getLandmarks());
        }
        if (request.getPhotos() != null) {
            area.setPhotos(request.getPhotos());
        }
        if (request.getLatitude() != null && request.getLongitude() != null) {
            area.setCoordinates(Area.Coordinates.builder()
                    .latitude(request.getLatitude())
                    .longitude(request.getLongitude())
                    .build());
        }
        Area updatedArea = areaRepository.save(area);
        return AreaResponse.fromArea(updatedArea);
    }

    // Get or create area by name and city
    public Area getOrCreateArea(String name, String city, String state,
                                Double latitude, Double longitude) {
        return areaRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Area newArea = Area.builder()
                            .name(name)
                            .city(city)
                            .state(state)
                            .country("India")
                            .coordinates(Area.Coordinates.builder()
                                    .latitude(latitude)
                                    .longitude(longitude)
                                    .build())
                            .overallRating(0.0)
                            .totalReviews(0)
                            .build();
                    return areaRepository.save(newArea);
                });
    }

    // Check if area exists
    public boolean areaExists(String areaId) {
        return areaRepository.existsById(areaId);
    }

    // --- ADDED THIS METHOD ---
    // Delete area (admin only)
    public void deleteArea(String areaId) {
        // 1. Check if the area exists, throw exception if not
        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Area", "id", areaId));

        // 2. Delete the area
        areaRepository.delete(area);
    }
}