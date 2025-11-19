package com.Linka.Backend.repository;

import com.Linka.Backend.entity.User;
import com.Linka.Backend.entity.enums.UserType;
import com.Linka.Backend.entity.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Find by unique identifiers
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    
    // Verification related queries
    List<User> findByVerificationStatus(VerificationStatus status);
    List<User> findByVerificationStatusAndUserType(VerificationStatus status, UserType userType);
    
    // Search and filtering
    @Query("SELECT u FROM User u WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.businessName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "(:userType IS NULL OR u.userType = :userType) AND " +
           "(:verificationStatus IS NULL OR u.verificationStatus = :verificationStatus)")
    Page<User> findBySearchCriteria(
            @Param("searchTerm") String searchTerm,
            @Param("userType") UserType userType,
            @Param("verificationStatus") VerificationStatus verificationStatus,
            Pageable pageable);
    
    // Location-based queries
    @Query("SELECT u FROM User u WHERE LOWER(u.preferredLocation) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<User> findByLocation(@Param("location") String location);
    
    // Business-related queries
    List<User> findByUserType(UserType business);
    List<User> findByUserTypeAndBusinessVerified(UserType business, Boolean verified);
    
    // Security-related queries
    Optional<User> findByEmailAndIsActiveTrue(String email);
    List<User> findByAccountLockedUntilAfter(LocalDateTime dateTime);
    List<User> findByFailedLoginAttemptsGreaterThanEqual(Integer attempts);
    
    // Admin queries
    @Query("SELECT u FROM User u WHERE u.verificationStatus = 'PENDING' ORDER BY u.createdAt ASC")
    List<User> findPendingVerifications();
    
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :date AND u.isActive = true")
    List<User> findInactiveUsers(@Param("date") LocalDateTime date);
    
    // Statistics
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate AND u.createdAt <= :endDate")
    Long countUsersCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.verificationStatus = 'VERIFIED' AND u.updatedAt >= :date")
    Long countVerifiedUsersSince(@Param("date") LocalDateTime date);
    
    @Query("SELECT u.userType, COUNT(u) FROM User u GROUP BY u.userType")
    List<Object[]> countUsersByType();
    
    @Query("SELECT u.verificationStatus, COUNT(u) FROM User u GROUP BY u.verificationStatus")
    List<Object[]> countUsersByVerificationStatus();
}