package com.example.demo.dto.match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Request DTO for creating or updating a Match.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchRequestDTO {

    @NotNull(message = "Season ID is required")
    private Long seasonId;

    @NotNull(message = "Match number is required")
    private Integer matchNumber;

    @NotNull(message = "Match name is required")
    @Size(max = 200, message = "Match name cannot exceed 200 characters")
    private String name;

    @NotNull(message = "Team 1 ID is required")
    private Long team1Id;

    @NotNull(message = "Team 2 ID is required")
    private Long team2Id;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @Size(max = 200, message = "Venue cannot exceed 200 characters")
    private String venue;

    private String status; // SCHEDULED, LIVE, COMPLETED, CANCELLED
}
