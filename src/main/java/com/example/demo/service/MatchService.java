package com.example.demo.service;

import com.example.demo.dto.match.MatchRequestDTO;
import com.example.demo.dto.match.MatchResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Match operations.
 */
public interface MatchService {

    /**
     * Create a new match (ADMIN only).
     */
    MatchResponseDTO createMatch(MatchRequestDTO requestDTO);

    /**
     * Update an existing match (ADMIN only).
     */
    MatchResponseDTO updateMatch(Long matchId, MatchRequestDTO requestDTO);

    /**
     * Get match by ID.
     */
    MatchResponseDTO getMatchById(Long matchId);

    /**
     * Get all matches with pagination.
     */
    Page<MatchResponseDTO> getAllMatches(Pageable pageable);

    /**
     * Get matches by season ID.
     */
    Page<MatchResponseDTO> getMatchesBySeason(Long seasonId, Pageable pageable);

    /**
     * Get upcoming matches.
     */
    Page<MatchResponseDTO> getUpcomingMatches(Pageable pageable);

    /**
     * Soft delete a match (ADMIN only).
     */
    void deleteMatch(Long matchId);
}
