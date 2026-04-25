package com.example.demo.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Leaderboard information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardResponseDTO {

    private Long id;
    private Long userId;
    private String username;
    private String email;
    private Long seasonId;
    private String seasonName;
    private Integer totalPoints;
    private Integer rank;
    private Integer correctMatchPredictions;
    private Integer correctTossPredictions;
    private Integer correctPotmPredictions;
    private Integer totalMatchesPredicted;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}
