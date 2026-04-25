package com.example.demo.dto.player;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;/**
 * Response DTO for Player information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerResponseDTO {

    private Long id;
    private String name;
    private Long teamId;
    private String teamName;
    private String teamCode;
    private String role;
    private Integer jerseyNumber;
    private String battingStyle;
    private String bowlingStyle;
    private String nationality;
    private LocalDate dateOfBirth;
    private String photoUrl;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
