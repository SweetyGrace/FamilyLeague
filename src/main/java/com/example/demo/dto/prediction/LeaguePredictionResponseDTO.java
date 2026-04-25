package com.example.demo.dto.prediction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for League Prediction.
 * Represents one team's predicted final position in the standings.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaguePredictionResponseDTO {

    private Long id;
    private Long userId;
    private String username;
    private Long seasonId;
    private String seasonName;
    private Long predictedTeamId;
    private String predictedTeamName;
    private String predictedTeamCode;
    private Integer position;
    private Integer actualPosition;
    private Integer pointsEarned;
    private Boolean isCorrect;
    private Boolean isLocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
