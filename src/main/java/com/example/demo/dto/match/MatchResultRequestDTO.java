package com.example.demo.dto.match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating Match Results.
 * Admin submits actual match outcomes for scoring predictions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResultRequestDTO {

    @NotNull(message = "Match ID is required")
    private Long matchId;

    private Long winnerId; // Team that won (null if tied/abandoned)

    private Long tossWinnerId; // Team that won the toss

    private Long playerOfTheMatchId; // Player of the match

    private Boolean isTied = false;

    @Size(max = 50, message = "Team 1 score cannot exceed 50 characters")
    private String team1Score; // e.g., "180/6"

    @Size(max = 50, message = "Team 2 score cannot exceed 50 characters")
    private String team2Score; // e.g., "175/9"

    @Size(max = 500, message = "Result summary cannot exceed 500 characters")
    private String resultSummary; // e.g., "MI won by 5 runs"

    private String notes; // Additional notes
}
