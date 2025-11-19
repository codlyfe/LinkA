package com.Linka.Backend.repository;

import com.Linka.Backend.entity.Listing;
import com.Linka.Backend.entity.enums.ListingCategory;
import com.Linka.Backend.entity.enums.PropertyType;
import com.Linka.Backend.entity.enums.VehicleCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Listing entity operations
 */
@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {
    
    // Basic filtering
    List<Listing> findByUserIdAndIsActiveTrue(Long userId);
    List<Listing> findByCategoryAndIsActiveTrue(ListingCategory category);
    List<Listing> findByStatusAndIsActiveTrue(String status);
    
    // Search functionality
    @Query("SELECT l FROM Listing l WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(l.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(l.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "(:category IS NULL OR l.category = :category) AND " +
           "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:minPrice IS NULL OR l.priceUGX >= :minPrice) AND " +
           "(:maxPrice IS NULL OR l.priceUGX <= :maxPrice) AND " +
           "(:verifiedOnly IS NULL OR (CASE WHEN :verifiedOnly = true THEN l.verifiedSeller = true ELSE true END)) AND " +
           "l.isActive = true")
    Page<Listing> findBySearchCriteria(
            @Param("searchTerm") String searchTerm,
            @Param("category") ListingCategory category,
            @Param("location") String location,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("verifiedOnly") Boolean verifiedOnly,
            Pageable pageable);
    
    // Location-based search
    @Query("SELECT l FROM Listing l WHERE " +
           "LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%')) OR " +
           "LOWER(l.specificLocation) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<Listing> findByLocation(@Param("location") String location);
    
    // Price range search
    List<Listing> findByPriceUGXBetweenAndIsActiveTrue(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Property-specific queries
    @Query("SELECT l FROM Listing l WHERE l.category = 'HOMES_LAND' AND " +
           "(:propertyType IS NULL OR l.propertyType = :propertyType) AND " +
           "(:bedrooms IS NULL OR l.bedrooms >= :bedrooms) AND " +
           "(:bathrooms IS NULL OR l.bathrooms >= :bathrooms) AND " +
           "(:furnished IS NULL OR l.furnished = :furnished) AND " +
           "(:hasSecurity IS NULL OR l.hasSecurity = :hasSecurity)")
    List<Listing> findPropertiesByCriteria(
            @Param("propertyType") PropertyType propertyType,
            @Param("bedrooms") Integer bedrooms,
            @Param("bathrooms") Integer bathrooms,
            @Param("furnished") Boolean furnished,
            @Param("hasSecurity") Boolean hasSecurity);
    
    // Vehicle-specific queries
    @Query("SELECT l FROM Listing l WHERE (l.category = 'VEHICLES' OR l.category = 'BODA_BODAS') AND " +
           "(:vehicleMake IS NULL OR LOWER(l.vehicleMake) LIKE LOWER(CONCAT('%', :vehicleMake, '%'))) AND " +
           "(:vehicleModel IS NULL OR LOWER(l.vehicleModel) LIKE LOWER(CONCAT('%', :vehicleModel, '%'))) AND " +
           "(:minYear IS NULL OR l.vehicleYear >= :minYear) AND " +
           "(:maxYear IS NULL OR l.vehicleYear <= :maxYear) AND " +
           "(:maxMileage IS NULL OR l.mileageKM <= :maxMileage) AND " +
           "(:vehicleCondition IS NULL OR l.vehicleCondition = :vehicleCondition)")
    List<Listing> findVehiclesByCriteria(
            @Param("vehicleMake") String vehicleMake,
            @Param("vehicleModel") String vehicleModel,
            @Param("minYear") Integer minYear,
            @Param("maxYear") Integer maxYear,
            @Param("maxMileage") Integer maxMileage,
            @Param("vehicleCondition") VehicleCondition vehicleCondition);
    
    // Boda Boda specific
    @Query("SELECT l FROM Listing l WHERE l.category = 'BODA_BODAS' AND " +
           "(:bodaMake IS NULL OR LOWER(l.bodaMake) LIKE LOWER(CONCAT('%', :bodaMake, '%')))")
    List<Listing> findBodaBodas(@Param("bodaMake") String bodaMake);
    
    // Goods category
    @Query("SELECT l FROM Listing l WHERE l.category = 'GOODS_MORE' AND " +
           "(:goodsCategory IS NULL OR LOWER(l.goodsCategory) LIKE LOWER(CONCAT('%', :goodsCategory, '%'))) AND " +
           "(:brand IS NULL OR LOWER(l.brand) LIKE LOWER(CONCAT('%', :brand, '%')))")
    List<Listing> findGoodsByCategory(
            @Param("goodsCategory") String goodsCategory,
            @Param("brand") String brand);
    
    // Featured and trending
    @Query("SELECT l FROM Listing l WHERE l.featured = true AND l.isActive = true ORDER BY l.createdAt DESC")
    List<Listing> findFeaturedListings(Pageable pageable);
    
    @Query("SELECT l FROM Listing l WHERE l.isActive = true ORDER BY l.viewCount DESC, l.contactCount DESC")
    List<Listing> findTrendingListings(Pageable pageable);
    
    // Recent listings
    @Query("SELECT l FROM Listing l WHERE l.isActive = true ORDER BY l.createdAt DESC")
    List<Listing> findRecentListings(Pageable pageable);
    
    // Popular locations
    @Query("SELECT l.location, COUNT(l) as listingCount FROM Listing l WHERE l.isActive = true " +
           "GROUP BY l.location ORDER BY listingCount DESC")
    List<Object[]> findPopularLocations();
    
    // Categories statistics
    @Query("SELECT l.category, COUNT(l) as listingCount FROM Listing l WHERE l.isActive = true " +
           "GROUP BY l.category ORDER BY listingCount DESC")
    List<Object[]> countListingsByCategory();
    
    // User activity
    List<Listing> findByUserId(Long userId);
    
    // Expired listings
    @Query("SELECT l FROM Listing l WHERE l.status = 'ACTIVE' AND l.updatedAt < :expiryDate")
    List<Listing> findExpiredListings(@Param("expiryDate") LocalDateTime expiryDate);
    
    // Geographic search (if coordinates are available)
    @Query("SELECT l FROM Listing l WHERE " +
           "l.latitude IS NOT NULL AND l.longitude IS NOT NULL AND " +
           "(6371 * acos(cos(radians(:latitude)) * cos(radians(l.latitude)) * " +
           "cos(radians(l.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(l.latitude)))) <= :radius")
    List<Listing> findByProximity(
            @Param("latitude") Double latitude,
            @Param("longitude") Double longitude,
            @Param("radius") Double radius); // radius in kilometers
    
    // Statistics
    @Query("SELECT COUNT(l) FROM Listing l WHERE l.createdAt >= :startDate AND l.createdAt <= :endDate")
    Long countListingsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(l) FROM Listing l WHERE l.verifiedSeller = true AND l.updatedAt >= :date")
    Long countVerifiedListingsSince(@Param("date") LocalDateTime date);
    
    @Query("SELECT AVG(l.priceUGX) FROM Listing l WHERE l.category = :category AND l.isActive = true")
    BigDecimal getAveragePriceByCategory(@Param("category") ListingCategory category);
}