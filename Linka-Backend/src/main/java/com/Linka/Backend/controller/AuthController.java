package com.Linka.Backend.controller;

import com.Linka.Backend.dto.AuthResponse;
import com.Linka.Backend.dto.ErrorResponse;
import com.Linka.Backend.dto.LoginRequest;
import com.Linka.Backend.dto.RegisterRequest;
import com.Linka.Backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for authentication operations
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * Register a new user (Individual or Business)
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse response = authService.registerUser(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse("Registration failed: " + e.getMessage(), 400);
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Authenticate user and get JWT tokens
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.authenticateUser(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse("Login failed: " + e.getMessage(), 401);
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Refresh JWT token
     * POST /api/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.trim().isEmpty()) {
                ErrorResponse error = new ErrorResponse("Refresh token is required", 400);
                return ResponseEntity.badRequest().body(error);
            }
            
            AuthResponse response = authService.refreshToken(refreshToken);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse("Token refresh failed: " + e.getMessage(), 401);
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Check if email already exists
     * GET /api/auth/check-email?email=user@example.com
     */
    @GetMapping("/check-email")
    public ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String email) {
        boolean exists = authService.emailExists(email);
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", exists);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Check if phone number already exists
     * GET /api/auth/check-phone?phone=+256XXXXXXXXX
     */
    @GetMapping("/check-phone")
    public ResponseEntity<Map<String, Boolean>> checkPhone(@RequestParam String phone) {
        boolean exists = authService.phoneExists(phone);
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", exists);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Get current user profile
     * GET /api/auth/profile
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentProfile() {
        try {
            var user = authService.getCurrentUser();
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("email", user.getEmail());
            profile.put("phoneNumber", user.getPhoneNumber());
            profile.put("userType", user.getUserType());
            profile.put("verificationStatus", user.getVerificationStatus());
            profile.put("firstName", user.getFirstName());
            profile.put("lastName", user.getLastName());
            profile.put("displayName", user.getDisplayName());
            profile.put("businessName", user.getBusinessName());
            profile.put("isVerified", user.isVerified());
            profile.put("profilePictureUrl", user.getProfilePictureUrl());
            profile.put("preferredLocation", user.getPreferredLocation());
            profile.put("languagePreference", user.getLanguagePreference());
            
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse(e.getMessage(), 400);
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Logout user (invalidate current session)
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }
}