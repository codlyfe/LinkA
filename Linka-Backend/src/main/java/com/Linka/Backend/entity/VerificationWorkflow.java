package com.Linka.Backend.entity;

import com.Linka.Backend.entity.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Entity representing the verification workflow for users
 * Tracks individual and business verification processes
 */
@Data
@Entity
@Table(name = "verification_workflows")
@EqualsAndHashCode(callSuper = true)
public class VerificationWorkflow extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_type", nullable = false)
    private com.Linka.Backend.entity.enums.UserType verificationType; // INDIVIDUAL or BUSINESS
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private VerificationStatus status = VerificationStatus.PENDING;
    
    // NIN Verification Steps (for individuals)
    @Column(name = "nin_submitted")
    private Boolean ninSubmitted = false;
    
    @Column(name = "nin_front_image_url")
    private String ninFrontImageUrl;
    
    @Column(name = "nin_back_image_url")
    private String ninBackImageUrl;
    
    @Column(name = "liveness_image_url")
    private String livenessImageUrl;
    
    @Column(name = "nin_verified")
    private Boolean ninVerified = false;
    
    @Column(name = "nin_verification_result")
    private String ninVerificationResult; // SUCCESS, FAILED, PENDING_REVIEW
    
    @Column(name = "nin_verified_at")
    private LocalDateTime ninVerifiedAt;
    
    @Column(name = "nin_api_response")
    private String ninApiResponse; // Raw API response for debugging
    
    // Business License Verification Steps
    @Column(name = "business_license_submitted")
    private Boolean businessLicenseSubmitted = false;
    
    @Column(name = "business_license_url")
    private String businessLicenseUrl;
    
    @Column(name = "ursb_registration_number")
    private String ursbRegistrationNumber;
    
    @Column(name = "business_verified")
    private Boolean businessVerified = false;
    
    @Column(name = "business_verification_result")
    private String businessVerificationResult;
    
    @Column(name = "business_verified_at")
    private LocalDateTime businessVerifiedAt;
    
    @Column(name = "business_api_response")
    private String businessApiResponse;
    
    // Admin Review
    @Column(name = "requires_admin_review", nullable = false)
    private Boolean requiresAdminReview = false;
    
    @Column(name = "admin_review_notes")
    private String adminReviewNotes;
    
    @Column(name = "reviewed_by_admin_id")
    private Long reviewedByAdminId;
    
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
    
    @Column(name = "rejection_reason")
    private String rejectionReason;
    
    // API Integration Details
    @Column(name = "verification_provider")
    private String verificationProvider; // raidiam, manual, etc.
    
    @Column(name = "provider_reference_id")
    private String providerReferenceId;
    
    @Column(name = "api_call_timestamp")
    private LocalDateTime apiCallTimestamp;
    
    @Column(name = "processing_time_ms")
    private Long processingTimeMs;
    
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;
    
    @Column(name = "last_retry_at")
    private LocalDateTime lastRetryAt;
    
    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;
    
    // Helper Methods
    public boolean isNinVerificationComplete() {
        return ninSubmitted && ninVerified != null && ninVerified;
    }
    
    public boolean isBusinessVerificationComplete() {
        return businessLicenseSubmitted && businessVerified != null && businessVerified;
    }
    
    public boolean isVerificationComplete() {
        if (verificationType == com.Linka.Backend.entity.enums.UserType.INDIVIDUAL) {
            return isNinVerificationComplete();
        } else {
            return isBusinessVerificationComplete();
        }
    }
    
    public boolean canRetryVerification() {
        return retryCount < 3; // Allow up to 3 retries
    }
    
    public void incrementRetryCount() {
        this.retryCount++;
        this.lastRetryAt = LocalDateTime.now();
        // Schedule next retry in 1 hour
        this.nextRetryAt = LocalDateTime.now().plusHours(1);
    }
}