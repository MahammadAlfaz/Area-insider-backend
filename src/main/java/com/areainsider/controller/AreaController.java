package com.areainsider.controller;

import com.areainsider.dto.request.AreaRequest;
import com.areainsider.dto.response.ApiResponse;
import com.areainsider.dto.response.AreaResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.service.AreaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*; // Updated to include DeleteMapping

import java.util.List;

@RestController
@RequestMapping("/api/areas")
@Tag(name = "Areas", description = "Area/Location management APIs")
public class AreaController {

    private final AreaService areaService;

    @Autowired
    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    // --- ADMIN: CREATE AREA ---
    @PostMapping
    @Operation(summary = "Create new area", description = "Add a new area/location (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AreaResponse>> createArea(
            @Valid @RequestBody AreaRequest request) {

        AreaResponse areaResponse = areaService.createArea(request);

        return new ResponseEntity<>(
                ApiResponse.success(areaResponse, "Area created successfully"),
                HttpStatus.CREATED
        );
    }

    // --- PUBLIC: GET AREA BY ID ---
    @GetMapping("/{areaId}")
    @Operation(summary = "Get area by ID", description = "Get area details by ID")
    public ResponseEntity<ApiResponse<AreaResponse>> getAreaById(
            @PathVariable String areaId) {

        AreaResponse areaResponse = areaService.getAreaById(areaId);

        return ResponseEntity.ok(
                ApiResponse.success(areaResponse, "Area retrieved successfully")
        );
    }

    // --- PUBLIC: GET ALL AREAS ---
    @GetMapping
    @Operation(summary = "Get all areas", description = "Get all areas with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<AreaResponse>>> getAllAreas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<AreaResponse> areas = areaService.getAllAreas(page, size);

        return ResponseEntity.ok(
                ApiResponse.success(areas, "Areas retrieved successfully")
        );
    }

    // --- PUBLIC: SEARCH ---
    @GetMapping("/search")
    @Operation(summary = "Search areas", description = "Search areas by keyword")
    public ResponseEntity<ApiResponse<PagedResponse<AreaResponse>>> searchAreas(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<AreaResponse> areas = areaService.searchAreas(keyword, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(areas, "Search results retrieved successfully")
        );
    }

    // --- PUBLIC: GET BY CITY ---
    @GetMapping("/city/{city}")
    @Operation(summary = "Get areas by city", description = "Get all areas in a city")
    public ResponseEntity<ApiResponse<PagedResponse<AreaResponse>>> getAreasByCity(
            @PathVariable String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<AreaResponse> areas = areaService.getAreasByCity(city, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(areas, "Areas retrieved successfully")
        );
    }

    // --- PUBLIC: NEARBY ---
    @GetMapping("/nearby")
    @Operation(summary = "Get nearby areas", description = "Get areas near a location")
    public ResponseEntity<ApiResponse<List<AreaResponse>>> getNearbyAreas(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5.0") Double radiusKm) {

        List<AreaResponse> areas = areaService.getNearbyAreas(latitude, longitude, radiusKm);

        return ResponseEntity.ok(
                ApiResponse.success(areas, "Nearby areas retrieved successfully")
        );
    }

    // --- PUBLIC: TOP RATED ---
    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated areas", description = "Get top 10 highest rated areas")
    public ResponseEntity<ApiResponse<List<AreaResponse>>> getTopRatedAreas() {

        List<AreaResponse> areas = areaService.getTopRatedAreas();

        return ResponseEntity.ok(
                ApiResponse.success(areas, "Top rated areas retrieved successfully")
        );
    }

    // --- PUBLIC: MOST REVIEWED ---
    @GetMapping("/most-reviewed")
    @Operation(summary = "Get most reviewed areas", description = "Get top 10 most reviewed areas")
    public ResponseEntity<ApiResponse<List<AreaResponse>>> getMostReviewedAreas() {

        List<AreaResponse> areas = areaService.getMostReviewedAreas();

        return ResponseEntity.ok(
                ApiResponse.success(areas, "Most reviewed areas retrieved successfully")
        );
    }

    // --- ADMIN: UPDATE AREA ---
    @PutMapping("/{areaId}")
    @Operation(summary = "Update area", description = "Update area details (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AreaResponse>> updateArea(
            @PathVariable String areaId,
            @Valid @RequestBody AreaRequest request) {

        AreaResponse areaResponse = areaService.updateArea(areaId, request);

        return ResponseEntity.ok(
                ApiResponse.success(areaResponse, "Area updated successfully")
        );
    }

    // --- NEW: ADMIN DELETE AREA (ADDED THIS) ---
    @DeleteMapping("/{areaId}")
    @Operation(summary = "Delete area", description = "Delete an area by ID (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteArea(@PathVariable String areaId) {

        areaService.deleteArea(areaId); // Make sure your Service has this method!

        return ResponseEntity.ok(
                ApiResponse.success(null, "Area deleted successfully")
        );
    }
}