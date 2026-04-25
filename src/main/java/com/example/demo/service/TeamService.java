package com.example.demo.service;

import com.example.demo.dto.team.TeamRequestDTO;
import com.example.demo.dto.team.TeamResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Team operations.
 */
public interface TeamService {

    /**
     * Create a new team (ADMIN only).
     */
    TeamResponseDTO createTeam(TeamRequestDTO requestDTO);

    /**
     * Update an existing team (ADMIN only).
     */
    TeamResponseDTO updateTeam(Long teamId, TeamRequestDTO requestDTO);

    /**
     * Get team by ID.
     */
    TeamResponseDTO getTeamById(Long teamId);

    /**
     * Get all teams with pagination.
     */
    Page<TeamResponseDTO> getAllTeams(Pageable pageable);

    /**
     * Search teams by name or code.
     */
    Page<TeamResponseDTO> searchTeams(String searchTerm, Pageable pageable);

    /**
     * Soft delete a team (ADMIN only).
     */
    void deleteTeam(Long teamId);
}
