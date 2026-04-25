package com.example.demo.service;

import com.example.demo.dto.league.LeagueRequestDTO;
import com.example.demo.dto.league.LeagueResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for League operations.
 * Provides business logic for managing sports leagues.
 */
public interface LeagueService {

    /**
     * Create a new league (ADMIN only).
     *
     * @param requestDTO League details
     * @return Created league information
     */
    LeagueResponseDTO createLeague(LeagueRequestDTO requestDTO);

    /**
     * Update an existing league (ADMIN only).
     *
     * @param leagueId   League ID to update
     * @param requestDTO Updated league details
     * @return Updated league information
     */
    LeagueResponseDTO updateLeague(Long leagueId, LeagueRequestDTO requestDTO);

    /**
     * Get league by ID.
     *
     * @param leagueId League ID
     * @return League information
     */
    LeagueResponseDTO getLeagueById(Long leagueId);

    /**
     * Get all leagues with pagination.
     *
     * @param pageable Pagination parameters
     * @return Page of leagues
     */
    Page<LeagueResponseDTO> getAllLeagues(Pageable pageable);

    /**
     * Search leagues by name or sport type.
     *
     * @param searchTerm Search term
     * @param pageable   Pagination parameters
     * @return Page of matching leagues
     */
    Page<LeagueResponseDTO> searchLeagues(String searchTerm, Pageable pageable);

    /**
     * Soft delete a league (ADMIN only).
     *
     * @param leagueId League ID to delete
     */
    void deleteLeague(Long leagueId);
}
