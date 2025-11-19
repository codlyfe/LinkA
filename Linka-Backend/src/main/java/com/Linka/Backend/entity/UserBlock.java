package com.Linka.Backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity representing user blocking functionality for safety
 */
@Data
@Entity
@Table(name = "user_blocks")
@EqualsAndHashCode(callSuper = true)
public class UserBlock extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser;
    
    @Column(name = "reason")
    private String reason;
    
    @Column(name = "is_permanent", nullable = false)
    private Boolean isPermanent = true;
    
    @Column(name = "unblock_at")
    private java.time.LocalDateTime unblockAt;
    
    @Column(name = "notes")
    private String notes;
}