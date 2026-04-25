package com.example.demo.dto.season;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Request DTO for creating or updating a Season.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonRequestDTO {

    @NotNull(message = "League ID is required")
    private Long leagueId;

    @NotNull(message = "Year is required")
    private Integer year;

    @NotBlank(message = "Season name is required")
    @Size(min = 2, max = 200, message = "Season name must be between 2 and 200 characters")
    private String name;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;

    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private String status; // DRAFT, UPCOMING, ONGOING, COMPLETED, CLOSED
}
