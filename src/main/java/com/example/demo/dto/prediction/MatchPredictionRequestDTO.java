package com.example.demo.dto.prediction;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for submitting a Match Prediction.
 * Includes winner, toss winner, and player of the match predictions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchPredictionRequestDTO {

    @NotNull(message = "Match ID is required")
    private Long matchId;

    private Long predictedWinnerId;
    private Long predictedTossWinnerId;
    private Long predictedPlayerOfTheMatchId;
}
