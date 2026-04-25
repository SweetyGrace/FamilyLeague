package com.example.demo.dto.prediction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Match Prediction.
 * Includes winner, toss winner, and player of the match predictions with individual points.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchPredictionResponseDTO {

    private Long id;
    private Long userId;
    private String username;
    private Long matchId;
    private String matchName;
    private String team1Name;
    private String team2Name;
    private LocalDateTime matchStartTime;
    
    private Long predictedWinnerId;
    private String predictedWinnerName;
    private Long predictedTossWinnerId;
    private String predictedTossWinnerName;
    private Long predictedPlayerOfTheMatchId;
    private String predictedPlayerOfTheMatchName;
    
    private Integer pointsWinner;
    private Integer pointsToss;
    private Integer pointsPotm;
    private Integer totalPoints;
    
    private Boolean isLocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
