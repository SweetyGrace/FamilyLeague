package com.example.demo.service;

import com.example.demo.dto.match.MatchResultRequestDTO;
import com.example.demo.dto.match.MatchResultResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Match Result operations.
 */
public interface MatchResultService {

    /**
     * Create a new match result.
     *
     * @param requestDTO Match result data
     * @return Created match result
     */
    MatchResultResponseDTO createMatchResult(MatchResultRequestDTO requestDTO);

    /**
     * Update an existing match result.
     *
     * @param resultId Match result ID
     * @param requestDTO Updated data
     * @return Updated match result
     */
    MatchResultResponseDTO updateMatchResult(Long resultId, MatchResultRequestDTO requestDTO);

    /**
     * Get match result by ID.
     *
     * @param resultId Match result ID
     * @return Match result
     */
    MatchResultResponseDTO getMatchResultById(Long resultId);

    /**
     * Get match result by match ID.
     *
     * @param matchId Match ID
     * @return Match result
     */
    MatchResultResponseDTO getMatchResultByMatchId(Long matchId);

    /**
     * Get all match results.
     *
     * @param pageable Pagination parameters
     * @return Page of match results
     */
    Page<MatchResultResponseDTO> getAllMatchResults(Pageable pageable);

    /**
     * Delete a match result.
     *
     * @param resultId Match result ID
     */
    void deleteMatchResult(Long resultId);
}
