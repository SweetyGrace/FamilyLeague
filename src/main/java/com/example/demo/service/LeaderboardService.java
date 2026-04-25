package com.example.demo.service;

import com.example.demo.dto.leaderboard.LeaderboardResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Leaderboard operations.
 * Handles rankings and points calculation.
 */
public interface LeaderboardService {

    /**
     * Get leaderboard for a specific season.
     */
    Page<LeaderboardResponseDTO> getLeaderboardBySeason(Long seasonId, Pageable pageable);

    /**
     * Get user's rank and points in a season.
     */
    LeaderboardResponseDTO getUserLeaderboardPosition(Long userId, Long seasonId);

    /**
     * Calculate and update leaderboard after match result is declared (ADMIN operation).
     * This should be called after updating match results.
     */
    void calculateLeaderboard(Long seasonId);
}
