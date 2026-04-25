package com.example.demo.service;

import com.example.demo.dto.prediction.LeaguePredictionRequestDTO;
import com.example.demo.dto.prediction.LeaguePredictionResponseDTO;
import com.example.demo.dto.prediction.MatchPredictionRequestDTO;
import com.example.demo.dto.prediction.MatchPredictionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Prediction operations.
 * Handles both League and Match predictions.
 */
public interface PredictionService {

    /**
     * Submit or update a league prediction.
     * Locked after X hours before season starts (configured in app.prediction.league-lock-hours).
     */
    LeaguePredictionResponseDTO submitLeaguePrediction(Long userId, LeaguePredictionRequestDTO requestDTO);

    /**
     * Get league prediction by user and season.
     */
    LeaguePredictionResponseDTO getLeaguePrediction(Long userId, Long seasonId);

    /**
     * Get all league predictions for a season.
     */
    Page<LeaguePredictionResponseDTO> getLeaguePredictionsBySeason(Long seasonId, Pageable pageable);

    /**
     * Submit or update a match prediction.
     * Locked X hours before match starts (configured in app.prediction.match-lock-hours).
     */
    MatchPredictionResponseDTO submitMatchPrediction(Long userId, MatchPredictionRequestDTO requestDTO);

    /**
     * Get match prediction by user and match.
     */
    MatchPredictionResponseDTO getMatchPrediction(Long userId, Long matchId);

    /**
     * Get all match predictions for a user.
     */
    Page<MatchPredictionResponseDTO> getUserMatchPredictions(Long userId, Pageable pageable);

    /**
     * Get all match predictions for a specific match.
     */
    Page<MatchPredictionResponseDTO> getMatchPredictionsByMatch(Long matchId, Pageable pageable);
}
