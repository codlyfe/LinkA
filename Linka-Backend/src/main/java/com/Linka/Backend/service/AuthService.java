package com.Linka.Backend.service;

import com.Linka.Backend.dto.AuthResponse;
import com.Linka.Backend.dto.LoginRequest;
import com.Linka.Backend.dto.RegisterRequest;
import com.Linka.Backend.entity.User;
import com.Linka.Backend.entity.enums.UserType;
import com.Linka.Backend.entity.enums.VerificationStatus;
import com.Linka.Backend.repository.UserRepository;
import com.Linka.Backend.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service class handling authentication and user registration operations
 */
@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * Register a new user (Individual or Business)
     */
    public AuthResponse registerUser(RegisterRequest request) {
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("User with email " + request.getEmail() + " already exists");
        }
        
        Optional<User> existingPhoneUser = userRepository.findByPhoneNumber(request.getPhoneNumber());
        if (existingPhoneUser.isPresent()) {
            throw new RuntimeException("User with phone number " + request.getPhoneNumber() + " already exists");
        }
        
        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setUserType(request.getUserType());
        user.setVerificationStatus(VerificationStatus.PENDING);
        user.setIsActive(true);
        user.setIsEmailVerified(false);
        user.setIsPhoneVerified(false);
        
        // Set common fields
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setLanguagePreference("en"); // Default to English
        
        // Set user-specific fields
        if (request.getUserType() == UserType.INDIVIDUAL) {
            user.setNinVerified(false);
            user.setDisplayName(request.getFirstName() + " " + request.getLastName().charAt(0) + ".");
        } else if (request.getUserType() == UserType.BUSINESS) {
            user.setBusinessName(request.getBusinessName());
            user.setBusinessRegistrationNumber(request.getBusinessRegistrationNumber());
            user.setBusinessLocation(request.getBusinessLocation());
            user.setContactPersonName(request.getContactPersonName());
            user.setBusinessVerified(false);
            user.setDisplayName(request.getBusinessName());
        }
        
        // Save user
        User savedUser = userRepository.save(user);
        
        // Generate JWT tokens
        String accessToken = jwtUtil.generateAccessToken(
            savedUser.getEmail(), 
            savedUser.getId(), 
            savedUser.getUserType().toString()
        );
        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getEmail());
        
        // Create user info for response
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
            savedUser.getId(),
            savedUser.getEmail(),
            savedUser.getPhoneNumber(),
            savedUser.getUserType(),
            savedUser.getVerificationStatus(),
            savedUser.getFirstName(),
            savedUser.getLastName()
        );
        
        return new AuthResponse(accessToken, refreshToken, jwtUtil.getExpirationTime(), userInfo);
    }
    
    /**
     * Authenticate user and generate JWT tokens
     */
    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(), 
                    loginRequest.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Get user from database
            User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Check if user is active
            if (!user.getIsActive()) {
                throw new RuntimeException("User account is inactive");
            }
            
            // Check if account is locked
            if (user.isAccountLocked()) {
                throw new RuntimeException("User account is temporarily locked");
            }
            
            // Update last login time
            user.setLastLoginAt(LocalDateTime.now());
            user.setFailedLoginAttempts(0); // Reset failed attempts on successful login
            userRepository.save(user);
            
            // Generate JWT tokens
            String accessToken = jwtUtil.generateAccessToken(
                user.getEmail(), 
                user.getId(), 
                user.getUserType().toString()
            );
            String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());
            
            // Create user info for response
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getUserType(),
                user.getVerificationStatus(),
                user.getFirstName(),
                user.getLastName()
            );
            
            return new AuthResponse(accessToken, refreshToken, jwtUtil.getExpirationTime(), userInfo);
            
        } catch (Exception e) {
            // Handle failed login attempts
            User user = userRepository.findByEmail(loginRequest.getEmail()).orElse(null);
            if (user != null) {
                int failedAttempts = user.getFailedLoginAttempts() + 1;
                user.setFailedLoginAttempts(failedAttempts);
                
                // Lock account after 5 failed attempts for 1 hour
                if (failedAttempts >= 5) {
                    user.setAccountLockedUntil(LocalDateTime.now().plusHours(1));
                }
                
                userRepository.save(user);
            }
            
            throw new RuntimeException("Invalid email or password");
        }
    }
    
    /**
     * Get current authenticated user
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("No authenticated user found");
        }
        
        String email = authentication.getName();
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
    }
    
    /**
     * Refresh JWT token
     */
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }
        
        String email = jwtUtil.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!user.getIsActive()) {
            throw new RuntimeException("User account is inactive");
        }
        
        // Generate new access token
        String newAccessToken = jwtUtil.generateAccessToken(
            user.getEmail(), 
            user.getId(), 
            user.getUserType().toString()
        );
        
        // Create user info for response
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
            user.getId(),
            user.getEmail(),
            user.getPhoneNumber(),
            user.getUserType(),
            user.getVerificationStatus(),
            user.getFirstName(),
            user.getLastName()
        );
        
        return new AuthResponse(newAccessToken, refreshToken, jwtUtil.getExpirationTime(), userInfo);
    }
    
    /**
     * Update user verification status
     */
    public void updateVerificationStatus(Long userId, VerificationStatus status) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setVerificationStatus(status);
        userRepository.save(user);
    }
    
    /**
     * Check if email exists
     */
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    
    /**
     * Check if phone number exists
     */
    public boolean phoneExists(String phoneNumber) {
        return userRepository.findByPhoneNumber(phoneNumber).isPresent();
    }
}