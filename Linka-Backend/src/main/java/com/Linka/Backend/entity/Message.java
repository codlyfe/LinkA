package com.Linka.Backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Entity representing individual messages in conversations
 */
@Data
@Entity
@Table(name = "messages")
@EqualsAndHashCode(callSuper = true)
public class Message extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;
    
    @Column(name = "content", nullable = false, length = 1000)
    private String content;
    
    @Column(name = "message_type", nullable = false)
    private String messageType = "TEXT"; // TEXT, IMAGE, QUICK_REPLY, LOCATION
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;
    
    @Column(name = "read_at")
    private LocalDateTime readAt;
    
    @Column(name = "quick_reply_key")
    private String quickReplyKey; // For quick replies like "Ndi mu nkola", "Oli wa?"
    
    @Column(name = "location_latitude")
    private Double locationLatitude;
    
    @Column(name = "location_longitude")
    private Double locationLongitude;
    
    @Column(name = "location_name")
    private String locationName;
    
    @Column(name = "is_deleted_by_sender", nullable = false)
    private Boolean isDeletedBySender = false;
    
    @Column(name = "is_deleted_by_receiver", nullable = false)
    private Boolean isDeletedByReceiver = false;
    
    @Column(name = "edited_at")
    private LocalDateTime editedAt;
    
    @Column(name = "original_content")
    private String originalContent; // To store original content when edited
    
    @Column(name = "safety_reported", nullable = false)
    private Boolean safetyReported = false;
    
    @Column(name = "safety_reason")
    private String safetyReason;
    
    @Column(name = "is_system_message", nullable = false)
    private Boolean isSystemMessage = false;
    
    @Column(name = "system_message_type")
    private String systemMessageType; // WELCOME, SAFETY_TIP, etc.
    
    @Column(name = "is_automated", nullable = false)
    private Boolean isAutomated = false;
    
    // Helper Methods
    public boolean isDeletedFor(User user) {
        if (sender.getId().equals(user.getId())) {
            return isDeletedBySender;
        } else {
            return isDeletedByReceiver;
        }
    }
    
    public boolean isVisibleFor(User user) {
        return !isDeletedFor(user);
    }
    
    public void markAsRead() {
        if (!isRead) {
            isRead = true;
            readAt = LocalDateTime.now();
        }
    }
    
    public boolean isQuickReply() {
        return "QUICK_REPLY".equals(messageType);
    }
    
    public boolean isLocationMessage() {
        return "LOCATION".equals(messageType);
    }
    
    public boolean isImageMessage() {
        return "IMAGE".equals(messageType);
    }
}