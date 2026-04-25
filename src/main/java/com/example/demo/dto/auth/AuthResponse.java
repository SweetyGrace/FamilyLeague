package com.example.demo.dto.auth;

import lombok.*;

import java.util.Set;

/**
 * Response DTO containing JWT token and user information after login/registration.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String type= "Bearer";
    private Long userId;
    private String username;
    private String email;
    private Set<String> roles;
}
