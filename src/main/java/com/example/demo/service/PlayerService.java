package com.example.demo.service;

import com.example.demo.dto.player.PlayerRequestDTO;
import com.example.demo.dto.player.PlayerResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Player operations.
 */
public interface PlayerService {

    /**
     * Create a new player (ADMIN only).
     */
    PlayerResponseDTO createPlayer(PlayerRequestDTO requestDTO);

    /**
     * Update an existing player (ADMIN only).
     */
    PlayerResponseDTO updatePlayer(Long playerId, PlayerRequestDTO requestDTO);

    /**
     * Get player by ID.
     */
    PlayerResponseDTO getPlayerById(Long playerId);

    /**
     * Get all players with pagination.
     */
    Page<PlayerResponseDTO> getAllPlayers(Pageable pageable);

    /**
     * Search players by name.
     */
    Page<PlayerResponseDTO> searchPlayers(String searchTerm, Pageable pageable);

    /**
     * Soft delete a player (ADMIN only).
     */
    void deletePlayer(Long playerId);
}
