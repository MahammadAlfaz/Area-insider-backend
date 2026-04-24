package com.areainsider.service;

import com.areainsider.dto.request.ListingRequest;
import com.areainsider.dto.response.ListingResponse;
import com.areainsider.dto.response.PagedResponse;
import com.areainsider.enums.ListingType;
import com.areainsider.enums.PropertyType;
import com.areainsider.exception.ResourceNotFoundException;
import com.areainsider.exception.UnauthorizedException;
import com.areainsider.model.HousingListing;
import com.areainsider.model.User;
import com.areainsider.repository.ListingRepository;
import com.areainsider.security.SecurityUtils;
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
public class ListingService {

    private final ListingRepository listingRepository;
    private final AreaService areaService;
    private final UserService userService;

    @Autowired
    public ListingService(ListingRepository listingRepository,
                          AreaService areaService,
                          UserService userService) {
        this.listingRepository = listingRepository;
        this.areaService = areaService;
        this.userService = userService;
    }

    // Create new listing
    public ListingResponse createListing(ListingRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to create a listing");
        }

        // Check if area exists
        if (!areaService.areaExists(request.getAreaId())) {
            throw new ResourceNotFoundException("Area", "id", request.getAreaId());
        }

        // Get user details
        User user = userService.getUserEntity(userId);

        // Create property location
        HousingListing.PropertyLocation location = HousingListing.PropertyLocation.builder()
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .landmark(request.getLandmark())
                .build();

        // Create listing
        HousingListing listing = HousingListing.builder()
                .areaId(request.getAreaId())
                .userId(userId)
                .userName(user.getFullName())
                .userPhone(user.getPhone())
                .listingType(request.getListingType())
                .propertyType(request.getPropertyType())
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .deposit(request.getDeposit())
                .maintenanceCharges(request.getMaintenanceCharges())
                .areaSqft(request.getAreaSqft())
                .bedrooms(request.getBedrooms())
                .bathrooms(request.getBathrooms())
                .floor(request.getFloor())
                .totalFloors(request.getTotalFloors())
                .furnishing(request.getFurnishing())
                .amenities(request.getAmenities())
                .photos(request.getPhotos())
                .location(location)
                .contactName(request.getContactName())
                .contactPhone(request.getContactPhone())
                .contactEmail(request.getContactEmail())
                .isAvailable(true)
                .availableFrom(request.getAvailableFrom())
                .viewCount(0)
                .isActive(true)
                .build();

        HousingListing savedListing = listingRepository.save(listing);
        return ListingResponse.fromListing(savedListing);
    }

    // Get listing by ID
    public ListingResponse getListingById(String listingId) {
        HousingListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", "id", listingId));

        // Increment view count
        listing.setViewCount(listing.getViewCount() + 1);
        listingRepository.save(listing);

        return ListingResponse.fromListing(listing);
    }

    // Get listings by area (paginated)
    public PagedResponse<ListingResponse> getListingsByArea(String areaId, int page,
                                                            int size, String sortBy) {
        Pageable pageable = createPageable(page, size, sortBy);
        Page<HousingListing> listingsPage = listingRepository
                .findByAreaIdAndIsActiveAndIsAvailable(areaId, true, true, pageable);

        List<ListingResponse> content = listingsPage.getContent().stream()
                .map(ListingResponse::fromListing)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, listingsPage.getTotalElements());
    }

    // Get listings by area and type
    public PagedResponse<ListingResponse> getListingsByAreaAndType(
            String areaId, ListingType listingType, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<HousingListing> listingsPage = listingRepository
                .findByAreaIdAndListingTypeAndIsActiveAndIsAvailable(
                        areaId, listingType, true, true, pageable);

        List<ListingResponse> content = listingsPage.getContent().stream()
                .map(ListingResponse::fromListing)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, listingsPage.getTotalElements());
    }

    // Get listings by area and property type
    public PagedResponse<ListingResponse> getListingsByAreaAndPropertyType(
            String areaId, PropertyType propertyType, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<HousingListing> listingsPage = listingRepository
                .findByAreaIdAndPropertyTypeAndIsActiveAndIsAvailable(
                        areaId, propertyType, true, true, pageable);

        List<ListingResponse> content = listingsPage.getContent().stream()
                .map(ListingResponse::fromListing)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, listingsPage.getTotalElements());
    }

    // Get listings by price range
    public PagedResponse<ListingResponse> getListingsByPriceRange(
            String areaId, Double minPrice, Double maxPrice, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("price").ascending());
        Page<HousingListing> listingsPage = listingRepository
                .findByPriceRange(areaId, minPrice, maxPrice, pageable);

        List<ListingResponse> content = listingsPage.getContent().stream()
                .map(ListingResponse::fromListing)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, listingsPage.getTotalElements());
    }

    // Get listings by user
    public PagedResponse<ListingResponse> getListingsByUser(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<HousingListing> listingsPage = listingRepository
                .findByUserIdAndIsActive(userId, true, pageable);

        List<ListingResponse> content = listingsPage.getContent().stream()
                .map(ListingResponse::fromListing)
                .collect(Collectors.toList());

        return PagedResponse.of(content, page, size, listingsPage.getTotalElements());
    }

    // Get my listings
    public PagedResponse<ListingResponse> getMyListings(int page, int size) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to view your listings");
        }
        return getListingsByUser(userId, page, size);
    }

    // Update listing
    public ListingResponse updateListing(String listingId, ListingRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to update listing");
        }

        HousingListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", "id", listingId));

        // Check if user is the owner
        if (!listing.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only update your own listings");
        }

        // Update fields
        if (request.getTitle() != null) {
            listing.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            listing.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            listing.setPrice(request.getPrice());
        }
        if (request.getDeposit() != null) {
            listing.setDeposit(request.getDeposit());
        }
        if (request.getPhotos() != null) {
            listing.setPhotos(request.getPhotos());
        }
        if (request.getAmenities() != null) {
            listing.setAmenities(request.getAmenities());
        }
        if (request.getContactName() != null) {
            listing.setContactName(request.getContactName());
        }
        if (request.getContactPhone() != null) {
            listing.setContactPhone(request.getContactPhone());
        }
        if (request.getAvailableFrom() != null) {
            listing.setAvailableFrom(request.getAvailableFrom());
        }

        listing.setUpdatedAt(LocalDateTime.now());
        HousingListing updatedListing = listingRepository.save(listing);

        return ListingResponse.fromListing(updatedListing);
    }

    // Toggle listing availability
    public ListingResponse toggleAvailability(String listingId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to update listing");
        }

        HousingListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", "id", listingId));

        // Check if user is the owner
        if (!listing.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only update your own listings");
        }

        listing.setAvailable(!listing.isAvailable());
        listing.setUpdatedAt(LocalDateTime.now());
        HousingListing updatedListing = listingRepository.save(listing);

        return ListingResponse.fromListing(updatedListing);
    }

    // Delete listing
    public void deleteListing(String listingId) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login to delete listing");
        }

        HousingListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", "id", listingId));

        // Check if user is the owner or admin
        if (!listing.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("You can only delete your own listings");
        }

        // Soft delete
        listing.setActive(false);
        listing.setUpdatedAt(LocalDateTime.now());
        listingRepository.save(listing);
    }

    // Get recent listings
    public List<ListingResponse> getRecentListings() {
        List<HousingListing> listings = listingRepository
                .findTop10ByIsActiveAndIsAvailableOrderByCreatedAtDesc(true, true);

        return listings.stream()
                .map(ListingResponse::fromListing)
                .collect(Collectors.toList());
    }

    // Helper method to create pageable with sorting
    private Pageable createPageable(int page, int size, String sortBy) {
        Sort sort;
        switch (sortBy != null ? sortBy.toLowerCase() : "newest") {
            case "oldest":
                sort = Sort.by("createdAt").ascending();
                break;
            case "price_low":
                sort = Sort.by("price").ascending();
                break;
            case "price_high":
                sort = Sort.by("price").descending();
                break;
            case "newest":
            default:
                sort = Sort.by("createdAt").descending();
                break;
        }
        return PageRequest.of(page, size, sort);
    }
}