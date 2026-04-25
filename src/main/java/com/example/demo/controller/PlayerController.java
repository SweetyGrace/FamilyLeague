package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.player.PlayerRequestDTO;
import com.example.demo.dto.player.PlayerResponseDTO;
import com.example.demo.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Player management.
 */
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Player Management", description = "APIs for managing players")
@SecurityRequirement(name = "bearerAuth")
public class PlayerController {

    private final PlayerService playerService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new player", description = "Create a new player (Admin only)")
    public ResponseEntity<ApiResponse<PlayerResponseDTO>> createPlayer(
            @Valid @RequestBody PlayerRequestDTO requestDTO) {
        PlayerResponseDTO response = playerService.createPlayer(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Player created successfully"));
    }

    @PutMapping("/{playerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a player", description = "Update an existing player (Admin only)")
    public ResponseEntity<ApiResponse<PlayerResponseDTO>> updatePlayer(
            @PathVariable Long playerId,
            @Valid @RequestBody PlayerRequestDTO requestDTO) {
        PlayerResponseDTO response = playerService.updatePlayer(playerId, requestDTO);
        return ResponseEntity.ok(ApiResponse.success(response, "Player updated successfully"));
    }

    @GetMapping("/{playerId}")
    @Operation(summary = "Get player by ID", description = "Retrieve a specific player by its ID")
    public ResponseEntity<ApiResponse<PlayerResponseDTO>> getPlayerById(@PathVariable Long playerId) {
        PlayerResponseDTO response = playerService.getPlayerById(playerId);
        return ResponseEntity.ok(ApiResponse.success(response, "Player retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all players", description = "Retrieve all players with pagination and sorting")
    public ResponseEntity<ApiResponse<Page<PlayerResponseDTO>>> getAllPlayers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<PlayerResponseDTO> response = playerService.getAllPlayers(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Players retrieved successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search players", description = "Search players by name")
    public ResponseEntity<ApiResponse<Page<PlayerResponseDTO>>> searchPlayers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<PlayerResponseDTO> response = playerService.searchPlayers(query, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Search completed successfully"));
    }

    @DeleteMapping("/{playerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a player", description = "Soft delete a player (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deletePlayer(@PathVariable Long playerId) {
        playerService.deletePlayer(playerId);
        return ResponseEntity.ok(ApiResponse.success(null, "Player deleted successfully"));
    }
}
