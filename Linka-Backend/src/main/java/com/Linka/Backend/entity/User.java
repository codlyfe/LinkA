package com.Linka.Backend.entity;

import com.Linka.Backend.entity.enums.UserType;
import com.Linka.Backend.entity.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * Main User entity supporting both Individual and Business accounts
 * with Ugandan verification requirements
 */
@Data
@Entity
@Table(name = "users")
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity {
    
    @Column(name = "email", unique = true, nullable = false)
    private String email;
    
    @Column(name = "password", nullable = false)
    private String password;
    
    @Column(name = "phone_number", unique = true, nullable = false)
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;
    
    // User Profile Fields
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    @Column(name = "display_name")
    private String displayName; // e.g., "Peter K."
    
    @Column(name = "profile_picture_url")
    private String profilePictureUrl;
    
    // Individual Verification Fields
    @Column(name = "nin_number")
    private String ninNumber; // National Identification Number
    
    @Column(name = "nin_front_image_url")
    private String ninFrontImageUrl;
    
    @Column(name = "nin_back_image_url")
    private String ninBackImageUrl;
    
    @Column(name = "liveness_image_url")
    private String livenessImageUrl;
    
    @Column(name = "nin_verified", nullable = false)
    private Boolean ninVerified = false;
    
    // Business Verification Fields
    @Column(name = "business_name")
    private String businessName;
    
    @Column(name = "business_registration_number")
    private String businessRegistrationNumber;
    
    @Column(name = "business_license_url")
    private String businessLicenseUrl;
    
    @Column(name = "business_location")
    private String businessLocation;
    
    @Column(name = "contact_person_name")
    private String contactPersonName;
    
    @Column(name = "business_verified", nullable = false)
    private Boolean businessVerified = false;
    
    // Location & Preferences
    @Column(name = "preferred_location")
    private String preferredLocation; // District/City preference
    
    @Column(name = "default_currency", nullable = false)
    private String defaultCurrency = "UGX";
    
    @Column(name = "language_preference", nullable = false)
    private String languagePreference = "en"; // English with potential Luganda support
    
    // Account Security
    @Column(name = "is_phone_verified", nullable = false)
    private Boolean isPhoneVerified = false;
    
    @Column(name = "is_email_verified", nullable = false)
    private Boolean isEmailVerified = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "last_login_at")
    private java.time.LocalDateTime lastLoginAt;
    
    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;
    
    @Column(name = "account_locked_until")
    private java.time.LocalDateTime accountLockedUntil;
    
    // One-to-Many Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Listing> listings;
    
    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Message> sentMessages;
    
    @OneToMany(mappedBy = "receiver", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Message> receivedMessages;
    
    @OneToMany(mappedBy = "fromUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserBlock> blockedUsers;
    
    @OneToMany(mappedBy = "toUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserBlock> blockedByUsers;
    
    // Helper Methods
    public String getDisplayName() {
        if (displayName != null && !displayName.trim().isEmpty()) {
            return displayName;
        }
        
        if (userType == UserType.INDIVIDUAL) {
            return firstName != null && lastName != null ? 
                firstName + " " + lastName.charAt(0) + "." : 
                "Unknown User";
        } else {
            return businessName != null ? businessName : "Unknown Business";
        }
    }
    
    public boolean isVerified() {
        return (userType == UserType.INDIVIDUAL && ninVerified) ||
               (userType == UserType.BUSINESS && businessVerified);
    }
    
    public boolean isAccountLocked() {
        return accountLockedUntil != null && 
               java.time.LocalDateTime.now().isBefore(accountLockedUntil);
    }
}