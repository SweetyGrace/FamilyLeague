package com.example.demo.dto.player;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating or updating a Player.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerRequestDTO {

    @NotBlank(message = "Player name is required")
    @Size(min = 2, max = 200, message = "Player name must be between 2 and 200 characters")
    private String name;

    private Long teamId;

    @NotNull(message = "Player role is required")
    private String role; // BATSMAN, BOWLER, ALL_ROUNDER, WICKET_KEEPER

    private Integer jerseyNumber;

    @Size(max = 50, message = "Batting style cannot exceed 50 characters")
    private String battingStyle;

    @Size(max = 50, message = "Bowling style cannot exceed 50 characters")
    private String bowlingStyle;

    @Size(max = 100, message = "Nationality cannot exceed 100 characters")
    private String nationality;

    private LocalDate dateOfBirth;

    @Size(max = 500, message = "Photo URL cannot exceed 500 characters")
    private String photoUrl;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;
}
