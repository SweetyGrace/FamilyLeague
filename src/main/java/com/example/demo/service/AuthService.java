package com.example.demo.service;

import com.example.demo.dto.auth.AuthResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;

/**
 * Service interface for authentication operations.
 * Handles user registration and login with JWT token generation.
 */
public interface AuthService {

    /**
     * Registers a new user in the system.
     * 
     * @param request Registration details
     * @return AuthResponse containing JWT token and user information
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates a user and generates JWT token.
     * 
     * @param request Login credentials
     * @return AuthResponse containing JWT token and user information
     */
    AuthResponse login(LoginRequest request);
}
