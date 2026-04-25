package com.example.demo.dto.match;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Match information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResponseDTO {

    private Long id;
    private Long seasonId;
    private String seasonName;
    private Integer matchNumber;
    private String name;
    private Long team1Id;
    private String team1Name;
    private String team1Code;
    private Long team2Id;
    private String team2Name;
    private String team2Code;
    private LocalDateTime startTime;
    private String venue;
    private LocalDateTime predictionLockTime;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
