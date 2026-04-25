package com.example.demo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration for the Prediction Engine API.
 * Configures JWT bearer token authentication for Swagger UI.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Sports Prediction Engine API",
                version = "1.0.0",
                description = "REST API for sports league and match predictions with leaderboard functionality",
                contact = @Contact(
                        name = "API Support",
                        email = "support@predictionengine.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development Server"),
                @Server(url = "https://api.predictionengine.com", description = "Production Server")
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Enter JWT token obtained from /api/auth/login or /api/auth/register endpoint"
)
public class OpenAPIConfig {
}
