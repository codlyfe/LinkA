package com.Linka.Backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity representing user favorite listings
 */
@Data
@Entity
@Table(name = "user_favorites")
@EqualsAndHashCode(callSuper = true)
public class UserFavorite extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;
    
    @Column(name = "notes")
    private String notes; // User can add personal notes to their favorites
    
    @Column(name = "reminder_date")
    private java.time.LocalDateTime reminderDate; // For price drop reminders
    
    @Column(name = "alert_price")
    private java.math.BigDecimal alertPrice; // Alert when price drops below this
    
    @Column(name = "is_private", nullable = false)
    private Boolean isPrivate = false; // Whether this favorite is visible to others
}