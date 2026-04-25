package com.example.demo.service;

import com.example.demo.dto.season.SeasonRequestDTO;
import com.example.demo.dto.season.SeasonResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Season operations.
 */
public interface SeasonService {

    /**
     * Create a new season (ADMIN only).
     */
    SeasonResponseDTO createSeason(SeasonRequestDTO requestDTO);

    /**
     * Update an existing season (ADMIN only).
     */
    SeasonResponseDTO updateSeason(Long seasonId, SeasonRequestDTO requestDTO);

    /**
     * Get season by ID.
     */
    SeasonResponseDTO getSeasonById(Long seasonId);

    /**
     * Get all seasons with pagination.
     */
    Page<SeasonResponseDTO> getAllSeasons(Pageable pageable);

    /**
     * Get seasons by league ID.
     */
    Page<SeasonResponseDTO> getSeasonsByLeague(Long leagueId, Pageable pageable);

    /**
     * Soft delete a season (ADMIN only).
     */
    void deleteSeason(Long seasonId);
}
