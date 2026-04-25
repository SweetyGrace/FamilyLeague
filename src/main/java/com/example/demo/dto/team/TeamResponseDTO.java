package com.example.demo.dto.team;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Team information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamResponseDTO {

    private Long id;
    private String code;
    private String name;
    private String shortName;
    private String city;
    private String homeGround;
    private Integer foundedYear;
    private String colorPrimary;
    private String colorSecondary;
    private String logoUrl;
    private String coach;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
