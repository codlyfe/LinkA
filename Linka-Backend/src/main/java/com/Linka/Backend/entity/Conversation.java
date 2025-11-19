package com.Linka.Backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Entity representing chat conversations between users
 */
@Data
@Entity
@Table(name = "conversations")
@EqualsAndHashCode(callSuper = true)
public class Conversation extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant1_id", nullable = false)
    private User participant1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant2_id", nullable = false)
    private User participant2;
    
    @Column(name = "last_message", length = 500)
    private String lastMessage;
    
    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;
    
    @Column(name = "participant1_unread_count", nullable = false)
    private Integer participant1UnreadCount = 0;
    
    @Column(name = "participant2_unread_count", nullable = false)
    private Integer participant2UnreadCount = 0;
    
    @Column(name = "participant1_archived", nullable = false)
    private Boolean participant1Archived = false;
    
    @Column(name = "participant2_archived", nullable = false)
    private Boolean participant2Archived = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Helper Methods
    public User getOtherParticipant(User currentUser) {
        if (participant1.getId().equals(currentUser.getId())) {
            return participant2;
        }
        return participant1;
    }
    
    public boolean hasParticipant(User user) {
        return participant1.getId().equals(user.getId()) || 
               participant2.getId().equals(user.getId());
    }
    
    public Integer getUnreadCountFor(User user) {
        if (participant1.getId().equals(user.getId())) {
            return participant1UnreadCount;
        }
        return participant2UnreadCount;
    }
    
    public void markAsReadFor(User user) {
        if (participant1.getId().equals(user.getId())) {
            participant1UnreadCount = 0;
        } else {
            participant2UnreadCount = 0;
        }
    }
}