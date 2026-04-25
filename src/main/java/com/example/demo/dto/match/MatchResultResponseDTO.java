package com.example.demo.dto.match;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Match Result.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResultResponseDTO {

    private Long id;
    private Long matchId;
    private String matchName;
    
    private Long winnerId;
    private String winnerName;
    
    private Long tossWinnerId;
    private String tossWinnerName;
    
    private Long playerOfTheMatchId;
    private String playerOfTheMatchName;
    
    private Boolean isTied;
    private String team1Score;
    private String team2Score;
    private String resultSummary;
    private String notes;
    private Boolean pointsCalculated;
    
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
