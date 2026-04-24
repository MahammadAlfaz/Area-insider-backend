package com.areainsider.repository;

import com.areainsider.enums.ListingType;
import com.areainsider.enums.PropertyType;
import com.areainsider.model.HousingListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListingRepository extends MongoRepository<HousingListing, String> {

    // Find listings by area ID
    List<HousingListing> findByAreaId(String areaId);

    // Find listings by area ID (paginated)
    Page<HousingListing> findByAreaIdAndIsActiveAndIsAvailable(
            String areaId,
            boolean isActive,
            boolean isAvailable,
            Pageable pageable
    );

    // Find listings by user ID
    List<HousingListing> findByUserId(String userId);

    // Find listings by user ID (paginated)
    Page<HousingListing> findByUserIdAndIsActive(String userId, boolean isActive, Pageable pageable);

    // Find listings by listing type (RENT, SALE)
    Page<HousingListing> findByAreaIdAndListingTypeAndIsActiveAndIsAvailable(
            String areaId,
            ListingType listingType,
            boolean isActive,
            boolean isAvailable,
            Pageable pageable
    );

    // Find listings by property type
    Page<HousingListing> findByAreaIdAndPropertyTypeAndIsActiveAndIsAvailable(
            String areaId,
            PropertyType propertyType,
            boolean isActive,
            boolean isAvailable,
            Pageable pageable
    );

    // Find listings by price range
    @Query("{ 'areaId': ?0, 'price': { $gte: ?1, $lte: ?2 }, 'isActive': true, 'isAvailable': true }")
    Page<HousingListing> findByPriceRange(
            String areaId,
            Double minPrice,
            Double maxPrice,
            Pageable pageable
    );

    // Find listings by listing type and price range
    @Query("{ 'areaId': ?0, 'listingType': ?1, 'price': { $gte: ?2, $lte: ?3 }, 'isActive': true, 'isAvailable': true }")
    Page<HousingListing> findByListingTypeAndPriceRange(
            String areaId,
            ListingType listingType,
            Double minPrice,
            Double maxPrice,
            Pageable pageable
    );

    // Count listings by area
    long countByAreaIdAndIsActiveAndIsAvailable(String areaId, boolean isActive, boolean isAvailable);

    // Count listings by user
    long countByUserIdAndIsActive(String userId, boolean isActive);

    // Find recent listings
    List<HousingListing> findTop10ByIsActiveAndIsAvailableOrderByCreatedAtDesc(
            boolean isActive,
            boolean isAvailable
    );

    // Find listings ordered by price (low to high)
    Page<HousingListing> findByAreaIdAndIsActiveAndIsAvailableOrderByPriceAsc(
            String areaId,
            boolean isActive,
            boolean isAvailable,
            Pageable pageable
    );

    // Find listings ordered by price (high to low)
    Page<HousingListing> findByAreaIdAndIsActiveAndIsAvailableOrderByPriceDesc(
            String areaId,
            boolean isActive,
            boolean isAvailable,
            Pageable pageable
    );

    // Calculate average rent for property type in area
    @Aggregation(pipeline = {
            "{ $match: { 'areaId': ?0, 'propertyType': ?1, 'listingType': 'RENT', 'isActive': true } }",
            "{ $group: { _id: null, avgPrice: { $avg: '$price' }, minPrice: { $min: '$price' }, maxPrice: { $max: '$price' } } }"
    })
    Object calculateRentStats(String areaId, String propertyType);

    // Search listings by keyword
    @Query("{ 'areaId': ?0, 'isActive': true, 'isAvailable': true, $or: [ " +
            "{ 'title': { $regex: ?1, $options: 'i' } }, " +
            "{ 'description': { $regex: ?1, $options: 'i' } } " +
            "] }")
    Page<HousingListing> searchListings(String areaId, String keyword, Pageable pageable);
}