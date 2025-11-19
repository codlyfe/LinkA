package com.Linka.Backend.dto;

import com.Linka.Backend.entity.enums.UserType;
import com.Linka.Backend.entity.enums.VerificationStatus;

/**
 * DTO for authentication responses containing tokens and user info
 */
public class AuthResponse {
    
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private UserInfo user;
    
    public static class UserInfo {
        private Long id;
        private String email;
        private String phoneNumber;
        private UserType userType;
        private VerificationStatus verificationStatus;
        private String firstName;
        private String lastName;
        private String displayName;
        private String businessName;
        private Boolean isVerified;
        private String profilePictureUrl;
        
        // Constructors
        public UserInfo() {}
        
        public UserInfo(Long id, String email, String phoneNumber, UserType userType, 
                       VerificationStatus verificationStatus, String firstName, String lastName) {
            this.id = id;
            this.email = email;
            this.phoneNumber = phoneNumber;
            this.userType = userType;
            this.verificationStatus = verificationStatus;
            this.firstName = firstName;
            this.lastName = lastName;
            this.isVerified = (verificationStatus == VerificationStatus.VERIFIED);
        }
        
        // Getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        
        public UserType getUserType() { return userType; }
        public void setUserType(UserType userType) { this.userType = userType; }
        
        public VerificationStatus getVerificationStatus() { return verificationStatus; }
        public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        
        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        
        public String getBusinessName() { return businessName; }
        public void setBusinessName(String businessName) { this.businessName = businessName; }
        
        public Boolean getIsVerified() { return isVerified; }
        public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }
        
        public String getProfilePictureUrl() { return profilePictureUrl; }
        public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
    }
    
    // Constructors
    public AuthResponse() {}
    
    public AuthResponse(String accessToken, String refreshToken, Long expiresIn, UserInfo user) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.user = user;
    }
    
    // Getters and setters
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    
    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }
    
    public UserInfo getUser() { return user; }
    public void setUser(UserInfo user) { this.user = user; }
}