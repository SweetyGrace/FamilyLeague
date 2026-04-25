package com.example.demo.service.impl;

import com.example.demo.dto.auth.AuthResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.entity.User;
import com.example.demo.enums.Role;
import com.example.demo.exception.BadRequestException;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * Implementation of AuthService for handling authentication operations.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Registers a new user with specified role (USER or ADMIN).
     * Validates that username and email are unique.
     * If role is ADMIN, requires existing ADMIN authentication (except for first user).
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.info("Attempting to register user: {} with role: {}", request.getUsername(), request.getRole());

        // Validate username uniqueness
        if (userRepository.existsByUsernameAndDeletedFalse(request.getUsername())) {
            logger.warn("Registration failed: username already exists - {}", request.getUsername());
            throw new BadRequestException("Username already exists");
        }

        // Validate email uniqueness
        if (userRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            logger.warn("Registration failed: email already exists - {}", request.getEmail());
            throw new BadRequestException("Email already exists");
        }

        // Determine role (default to USER if not specified)
        Role userRole = Role.USER;
        if (request.getRole() != null && !request.getRole().isEmpty()) {
            try {
                userRole = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role. Must be USER or ADMIN");
            }
            
            // If trying to create ADMIN, check authorization
            if (userRole == Role.ADMIN) {
                // Check if any ADMIN users exist in the system
                boolean adminExists = userRepository.findAll().stream()
                        .filter(u -> !u.getDeleted())
                        .anyMatch(u -> u.getRoles().contains(Role.ADMIN));
                
                // If ADMIN user exists, require ADMIN authentication
                if (adminExists) {
                    try {
                        Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                                .getContext().getAuthentication();
                        
                        if (authentication == null || !authentication.isAuthenticated() ||
                            authentication.getAuthorities().stream()
                                    .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                            logger.warn("Unauthorized attempt to create ADMIN user by: {}", 
                                    authentication != null ? authentication.getName() : "anonymous");
                            throw new BadRequestException("Only existing ADMIN users can create new ADMIN accounts");
                        }
                    } catch (BadRequestException e) {
                        throw e;  // Re-throw our BadRequestException
                    } catch (Exception e) {
                        logger.warn("Failed to verify ADMIN authentication: {}", e.getMessage());
                        throw new BadRequestException("Only existing ADMIN users can create new ADMIN accounts");
                    }
                } else {
                    logger.info("Creating first ADMIN user in the system");
                }
            }
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .avatarName(request.getAvatarName() != null ? request.getAvatarName() : request.getUsername())
                .active(true)
                .emailNotificationsEnabled(true)
                .build();

        user.addRole(userRole);

        // Save user
        user = userRepository.save(user);
        logger.info("User registered successfully: {} (ID: {})", user.getUsername(), user.getId());

        // Generate JWT token
        String roles = user.getRoles().stream()
                .map(role -> "ROLE_" + role.name())
                .collect(Collectors.joining(","));
        
        String token = jwtUtil.generateTokenFromUsername(user.getUsername(), user.getId(), roles);

        // Build response
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(Role::name).collect(Collectors.toSet()))
                .build();
    }

    /**
     * Authenticates user and generates JWT token.
     */
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        logger.info("Attempting login for user: {}", request.getUsername());

        // Authenticate credentials
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // Generate JWT token
        String token = jwtUtil.generateToken(authentication);

        // Fetch user details
        User user = userRepository.findByUsernameAndDeletedFalse(request.getUsername())
                .orElseThrow(() -> new BadRequestException("User not found"));

        logger.info("User logged in successfully: {} (ID: {})", user.getUsername(), user.getId());

        // Build response
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(Role::name).collect(Collectors.toSet()))
                .build();
    }
}
