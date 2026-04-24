package com.areainsider.controller;

import com.areainsider.dto.request.ListingRequest;
import com.areainsider.dto.response.ApiResponse;
import com.areainsider.dto.response.ListingResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.enums.ListingType;
import com.areainsider.enums.PropertyType;
import com.areainsider.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

@RestController
@RequestMapping("/api/listings")
@Tag(name = "Housing Listings", description = "Property listing management APIs")
public class ListingController {

    private final ListingService listingService;

    @Autowired
    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    @Operation(summary = "Create listing", description = "Create a new property listing")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ListingResponse>> createListing(
            @Valid @RequestBody ListingRequest request) {

        ListingResponse listingResponse = listingService.createListing(request);

        return new ResponseEntity<>(
                ApiResponse.success(listingResponse, "Listing created successfully"),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{listingId}")
    @Operation(summary = "Get listing by ID", description = "Get listing details by ID")
    public ResponseEntity<ApiResponse<ListingResponse>> getListingById(
            @PathVariable String listingId) {

        ListingResponse listingResponse = listingService.getListingById(listingId);

        return ResponseEntity.ok(
                ApiResponse.success(listingResponse, "Listing retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}")
    @Operation(summary = "Get listings by area", description = "Get all listings for an area")
    public ResponseEntity<ApiResponse<PagedResponse<ListingResponse>>> getListingsByArea(
            @PathVariable String areaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sortBy) {

        PagedResponse<ListingResponse> listings = listingService.getListingsByArea(
                areaId, page, size, sortBy);

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Listings retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}/type/{listingType}")
    @Operation(summary = "Get listings by type", description = "Get listings for an area by type (RENT/SALE)")
    public ResponseEntity<ApiResponse<PagedResponse<ListingResponse>>> getListingsByAreaAndType(
            @PathVariable String areaId,
            @PathVariable ListingType listingType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ListingResponse> listings = listingService.getListingsByAreaAndType(
                areaId, listingType, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Listings retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}/property-type/{propertyType}")
    @Operation(summary = "Get listings by property type", description = "Get listings for an area by property type")
    public ResponseEntity<ApiResponse<PagedResponse<ListingResponse>>> getListingsByAreaAndPropertyType(
            @PathVariable String areaId,
            @PathVariable PropertyType propertyType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ListingResponse> listings = listingService.getListingsByAreaAndPropertyType(
                areaId, propertyType, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Listings retrieved successfully")
        );
    }

    @GetMapping("/area/{areaId}/price-range")
    @Operation(summary = "Get listings by price range", description = "Get listings for an area within price range")
    public ResponseEntity<ApiResponse<PagedResponse<ListingResponse>>> getListingsByPriceRange(
            @PathVariable String areaId,
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ListingResponse> listings = listingService.getListingsByPriceRange(
                areaId, minPrice, maxPrice, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Listings retrieved successfully")
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get listings by user", description = "Get all listings by a user")
    public ResponseEntity<ApiResponse<PagedResponse<ListingResponse>>> getListingsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ListingResponse> listings = listingService.getListingsByUser(userId, page, size);

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Listings retrieved successfully")
        );
    }

    @GetMapping("/my-listings")
    @Operation(summary = "Get my listings", description = "Get current user's listings")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PagedResponse<ListingResponse>>> getMyListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ListingResponse> listings = listingService.getMyListings(page, size);

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Listings retrieved successfully")
        );
    }

    @PutMapping("/{listingId}")
    @Operation(summary = "Update listing", description = "Update an existing listing")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ListingResponse>> updateListing(
            @PathVariable String listingId,
            @Valid @RequestBody ListingRequest request) {

        ListingResponse listingResponse = listingService.updateListing(listingId, request);

        return ResponseEntity.ok(
                ApiResponse.success(listingResponse, "Listing updated successfully")
        );
    }

    @PatchMapping("/{listingId}/availability")
    @Operation(summary = "Toggle availability", description = "Toggle listing availability status")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<ListingResponse>> toggleAvailability(
            @PathVariable String listingId) {

        ListingResponse listingResponse = listingService.toggleAvailability(listingId);

        return ResponseEntity.ok(
                ApiResponse.success(listingResponse, "Availability updated successfully")
        );
    }

    @DeleteMapping("/{listingId}")
    @Operation(summary = "Delete listing", description = "Delete a listing")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<String>> deleteListing(
            @PathVariable String listingId) {

        listingService.deleteListing(listingId);

        return ResponseEntity.ok(
                ApiResponse.success("Listing deleted successfully")
        );
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent listings", description = "Get 10 most recent listings")
    public ResponseEntity<ApiResponse<List<ListingResponse>>> getRecentListings() {

        List<ListingResponse> listings = listingService.getRecentListings();

        return ResponseEntity.ok(
                ApiResponse.success(listings, "Recent listings retrieved successfully")
        );
    }
}