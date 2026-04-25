package com.example.demo.controller;

import com.example.demo.dto.auth.AuthResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.dto.common.ApiResponse;
import com.example.demo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication endpoints.
 * Handles user registration and login.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "APIs for user authentication and registration")
@SecurityRequirement(name = "")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * Registers a new user.
     * POST /api/auth/register
     * 
     * @param request Registration details (role optional: USER or ADMIN)
     * @return JWT token and user information
     * 
     * Notes:
     * - If role is not specified, defaults to USER
     * - To create ADMIN, either be the first user OR have existing ADMIN authentication
     * - First user in the system can be created as ADMIN without authentication
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", 
               description = "Creates a new user account. Role defaults to USER. To create ADMIN: either be first user or authenticate as existing ADMIN.")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("POST /api/auth/register - Registering user: {}", request.getUsername());
        
        AuthResponse response = authService.register(request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "User registered successfully"));
    }

    /**
     * Authenticates a user and returns JWT token.
     * POST /api/auth/login
     * 
     * @param request Login credentials
     * @return JWT token and user information
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates user and returns JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        logger.info("POST /api/auth/login - Login attempt for user: {}", request.getUsername());
        
        AuthResponse response = authService.login(request);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }
}
