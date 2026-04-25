package com.example.demo.dto.prediction;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for submitting league predictions.
 * Each prediction represents one team's predicted position in the season standings.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaguePredictionRequestDTO {

    @NotNull(message = "Season ID is required")
    private Long seasonId;

    @NotNull(message = "Predicted team ID is required")
    private Long predictedTeamId;

    @NotNull(message = "Position is required")
    @Min(value = 1, message = "Position must be at least 1")
    private Integer position;
}
