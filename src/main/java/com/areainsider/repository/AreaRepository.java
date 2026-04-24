package com.areainsider.repository;

import com.areainsider.model.Area;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AreaRepository extends MongoRepository<Area, String> {

    // Find by name (case-insensitive)
    Optional<Area> findByNameIgnoreCase(String name);

    // Find by city
    List<Area> findByCity(String city);

    // Find by city (paginated)
    Page<Area> findByCity(String city, Pageable pageable);

    // Find by state
    List<Area> findByState(String state);

    // Find by pincode
    Optional<Area> findByPincode(String pincode);

    // Search by name containing (case-insensitive)
    Page<Area> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Search by name or city containing
    @Query("{ $or: [ " +
            "{ 'name': { $regex: ?0, $options: 'i' } }, " +
            "{ 'city': { $regex: ?0, $options: 'i' } }, " +
            "{ 'state': { $regex: ?0, $options: 'i' } }, " +
            "{ 'pincode': { $regex: ?0, $options: 'i' } } " +
            "] }")
    Page<Area> searchAreas(String keyword, Pageable pageable);

    // Find areas with rating greater than
    List<Area> findByOverallRatingGreaterThanEqual(Double rating);

    // Find by city and state
    List<Area> findByCityAndState(String city, String state);

    // Check if area exists by name and city
    boolean existsByNameIgnoreCaseAndCityIgnoreCase(String name, String city);

    // Find nearby areas using coordinates (basic - for advanced use MongoDB geospatial)
    @Query("{ 'coordinates.latitude': { $gte: ?0, $lte: ?1 }, 'coordinates.longitude': { $gte: ?2, $lte: ?3 } }")
    List<Area> findNearbyAreas(Double minLat, Double maxLat, Double minLng, Double maxLng);

    // Find top rated areas
    List<Area> findTop10ByOrderByOverallRatingDesc();

    // Find most reviewed areas
    List<Area> findTop10ByOrderByTotalReviewsDesc();
}