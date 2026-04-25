package com.example.demo.dto.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating a Team.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamRequestDTO {

    @NotBlank(message = "Team code is required")
    @Size(min = 2, max = 10, message = "Team code must be between 2 and 10 characters")
    private String code;

    @NotBlank(message = "Team name is required")
    @Size(min = 2, max = 200, message = "Team name must be between 2 and 200 characters")
    private String name;

    @Size(max = 50, message = "Short name cannot exceed 50 characters")
    private String shortName;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @Size(max = 200, message = "Home ground cannot exceed 200 characters")
    private String homeGround;

    private Integer foundedYear;

    @Size(max = 7, message = "Color code cannot exceed 7 characters")
    private String colorPrimary;

    @Size(max = 7, message = "Color code cannot exceed 7 characters")
    private String colorSecondary;

    @Size(max = 500, message = "Logo URL cannot exceed 500 characters")
    private String logoUrl;

    @Size(max = 100, message = "Coach name cannot exceed 100 characters")
    private String coach;
}
