package com.Linka.Backend.service;

import com.Linka.Backend.entity.User;
import com.Linka.Backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Custom UserDetailsService implementation for Spring Security
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        
        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("User account is inactive");
        }
        
        // Check if account is locked
        if (user.isAccountLocked()) {
            throw new UsernameNotFoundException("User account is temporarily locked");
        }
        
        List<SimpleGrantedAuthority> authorities = getAuthorities(user);
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.getIsActive())
                .build();
    }
    
    @Transactional
    public UserDetails loadUserById(Long userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));
        
        return loadUserByUsername(user.getEmail());
    }
    
    private List<SimpleGrantedAuthority> getAuthorities(User user) {
        // Add role based on user type
        String role = user.getUserType() == com.Linka.Backend.entity.enums.UserType.BUSINESS ? 
            "ROLE_BUSINESS" : "ROLE_INDIVIDUAL";
        
        // Add verification status as authority
        String verificationRole = user.getVerificationStatus() == com.Linka.Backend.entity.enums.VerificationStatus.VERIFIED ?
            "ROLE_VERIFIED" : "ROLE_UNVERIFIED";
        
        return Arrays.asList(
            new SimpleGrantedAuthority(role),
            new SimpleGrantedAuthority(verificationRole),
            new SimpleGrantedAuthority("ROLE_USER")
        );
    }
}