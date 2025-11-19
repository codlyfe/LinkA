package com.Linka.Backend.entity;

import com.Linka.Backend.entity.enums.ListingCategory;
import com.Linka.Backend.entity.enums.PropertyType;
import com.Linka.Backend.entity.enums.VehicleCondition;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Entity representing listings in the marketplace
 * Supports all categories: Homes & Land, Vehicles, Boda Bodas, General Goods
 */
@Data
@Entity
@Table(name = "listings")
@EqualsAndHashCode(callSuper = true)
public class Listing extends BaseEntity {
    
    @Column(name = "title", nullable = false)
    private String title;
    
    @Column(name = "description", nullable = false, length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ListingCategory category;
    
    // Pricing
    @Column(name = "price_ugx", nullable = false)
    private BigDecimal priceUGX;
    
    @Column(name = "currency", nullable = false)
    private String currency = "UGX";
    
    @Column(name = "negotiable", nullable = false)
    private Boolean negotiable = true;
    
    // Location Information
    @Column(name = "location", nullable = false)
    private String location; // District/City
    
    @Column(name = "specific_location")
    private String specificLocation; // Specific area like "Kyanja", "Kira"
    
    @Column(name = "latitude")
    private Double latitude;
    
    @Column(name = "longitude")
    private Double longitude;
    
    @Column(name = "map_address")
    private String mapAddress; // Full address for maps
    
    // Images
    @ElementCollection
    @CollectionTable(name = "listing_images", joinColumns = @JoinColumn(name = "listing_id"))
    @Column(name = "image_url")
    private Set<String> imageUrls;
    
    @Column(name = "primary_image_url")
    private String primaryImageUrl;
    
    // Listing Status
    @Column(name = "status", nullable = false)
    private String status = "ACTIVE"; // ACTIVE, SOLD, EXPIRED, DRAFT, PAUSED
    
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;
    
    @Column(name = "favorite_count", nullable = false)
    private Integer favoriteCount = 0;
    
    @Column(name = "contact_count", nullable = false)
    private Integer contactCount = 0;
    
    // Contact Information
    @Column(name = "show_phone_number", nullable = false)
    private Boolean showPhoneNumber = true;
    
    @Column(name = "allow_chat", nullable = false)
    private Boolean allowChat = true;
    
    @Column(name = "featured", nullable = false)
    private Boolean featured = false;
    
    // Homes & Land specific fields
    @Column(name = "property_type")
    private PropertyType propertyType; // RENT, SALE, BOTH
    
    @Column(name = "bedrooms")
    private Integer bedrooms;
    
    @Column(name = "bathrooms")
    private Integer bathrooms;
    
    @Column(name = "square_feet")
    private Integer squareFeet;
    
    @Column(name = "furnished", nullable = false)
    private Boolean furnished = false;
    
    @Column(name = "has_parking", nullable = false)
    private Boolean hasParking = false;
    
    @Column(name = "has_security", nullable = false)
    private Boolean hasSecurity = false; // Gate, Guard, CCTV
    
    @Column(name = "land_size")
    private Integer landSize; // Square meters or acres
    
    @Column(name = "deed_type")
    private String deedType; // Freehold, Leasehold, etc.
    
    // Vehicles specific fields
    @Column(name = "vehicle_make")
    private String vehicleMake;
    
    @Column(name = "vehicle_model")
    private String vehicleModel;
    
    @Column(name = "vehicle_year")
    private Integer vehicleYear;
    
    @Column(name = "mileage_km")
    private Integer mileageKM;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_condition")
    private VehicleCondition vehicleCondition;
    
    @Column(name = "fuel_type")
    private String fuelType; // Petrol, Diesel, Hybrid, Electric
    
    @Column(name = "transmission")
    private String transmission; // Manual, Automatic
    
    @Column(name = "vehicle_type")
    private String vehicleType; // Car, SUV, Van, etc.
    
    @Column(name = "engine_size")
    private String engineSize;
    
    @Column(name = "has_logbook", nullable = false)
    private Boolean hasLogbook = false;
    
    @Column(name = "logbook_image_url")
    private String logbookImageUrl;
    
    // Boda Boda specific fields
    @Column(name = "boda_make")
    private String bodaMake; // Bajaj, Boxer, etc.
    
    @Column(name = "boda_stage")
    private String bodaStage; // Stage of registration
    
    @Column(name = "license_plate")
    private String licensePlate;
    
    // General Goods specific fields
    @Column(name = "goods_category")
    private String goodsCategory; // Phones, Fashion, Furniture, etc.
    
    @Column(name = "item_condition")
    private String itemCondition; // New, Used-Good, Used-Fair, Used-Poor
    
    @Column(name = "brand")
    private String brand;
    
    @Column(name = "model")
    private String model;
    
    @Column(name = "size")
    private String size;
    
    @Column(name = "color")
    private String color;
    
    // Payment and Availability
    @Column(name = "payment_options")
    private String paymentOptions; // Cash, Installments, Deposit, etc.
    
    @Column(name = "delivery_available", nullable = false)
    private Boolean deliveryAvailable = false;
    
    @Column(name = "meeting_location")
    private String meetingLocation; // Where to meet
    
    @Column(name = "availability_status")
    private String availabilityStatus = "AVAILABLE"; // AVAILABLE, RESERVED, SOLD
    
    // Owner relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // Moderation
    @Column(name = "is_approved", nullable = false)
    private Boolean isApproved = false;
    
    @Column(name = "admin_notes")
    private String adminNotes;
    
    @Column(name = "reported_count", nullable = false)
    private Integer reportedCount = 0;
    
    @Column(name = "verified_seller", nullable = false)
    private Boolean verifiedSeller = false;
    
    // Helper Methods
    public String getLocationDisplay() {
        if (specificLocation != null && !specificLocation.trim().isEmpty()) {
            return specificLocation + ", " + location;
        }
        return location;
    }
    
    public String getPriceDisplay() {
        return priceUGX.toString() + " " + currency;
    }
    
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
    
    public boolean isProperty() {
        return category == ListingCategory.HOMES_LAND;
    }
    
    public boolean isVehicle() {
        return category == ListingCategory.VEHICLES || category == ListingCategory.BODA_BODAS;
    }
    
    public boolean isGeneralGoods() {
        return category == ListingCategory.GOODS_MORE;
    }
}