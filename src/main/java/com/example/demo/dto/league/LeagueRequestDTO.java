package com.example.demo.dto.league;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating a League.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeagueRequestDTO {

    @NotBlank(message = "League code is required")
    @Size(min = 2, max = 20, message = "League code must be between 2 and 20 characters")
    private String code;

    @NotBlank(message = "League name is required")
    @Size(min = 2, max = 200, message = "League name must be between 2 and 200 characters")
    private String name;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;

    @Size(max = 50, message = "Sport cannot exceed 50 characters")
    private String sport;

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    private String country;

    @Size(max = 500, message = "Logo URL cannot exceed 500 characters")
    private String logoUrl;
}
