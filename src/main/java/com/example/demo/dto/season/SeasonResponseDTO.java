package com.example.demo.dto.season;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Season information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonResponseDTO {

    private Long id;
    private Long leagueId;
    private String leagueName;
    private Integer year;
    private String name;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime leaguePredictionLockTime;
    private Integer teamCount;
    private Integer matchCount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
