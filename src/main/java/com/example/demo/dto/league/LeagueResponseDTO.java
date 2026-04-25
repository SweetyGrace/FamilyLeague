package com.example.demo.dto.league;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for League information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeagueResponseDTO {

    private Long id;
    private String code;
    private String name;
    private String description;
    private String sport;
    private String country;
    private String logoUrl;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
