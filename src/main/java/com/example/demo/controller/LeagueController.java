package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.league.LeagueRequestDTO;
import com.example.demo.dto.league.LeagueResponseDTO;
import com.example.demo.service.LeagueService;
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
 * REST Controller for League management.
 * Provides endpoints for CRUD operations on leagues.
 */
@RestController
@RequestMapping("/api/leagues")
@RequiredArgsConstructor
@Tag(name = "League Management", description = "APIs for managing sports leagues")
@SecurityRequirement(name = "bearerAuth")
public class LeagueController {

    private final LeagueService leagueService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new league", description = "Create a new sports league (Admin only)")
    public ResponseEntity<ApiResponse<LeagueResponseDTO>> createLeague(
            @Valid @RequestBody LeagueRequestDTO requestDTO) {
        LeagueResponseDTO response = leagueService.createLeague(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "League created successfully"));
    }

    @PutMapping("/{leagueId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a league", description = "Update an existing league (Admin only)")
    public ResponseEntity<ApiResponse<LeagueResponseDTO>> updateLeague(
            @PathVariable Long leagueId,
            @Valid @RequestBody LeagueRequestDTO requestDTO) {
        LeagueResponseDTO response = leagueService.updateLeague(leagueId, requestDTO);
        return ResponseEntity.ok(ApiResponse.success(response, "League updated successfully"));
    }

    @GetMapping("/{leagueId}")
    @Operation(summary = "Get league by ID", description = "Retrieve a specific league by its ID")
    public ResponseEntity<ApiResponse<LeagueResponseDTO>> getLeagueById(@PathVariable Long leagueId) {
        LeagueResponseDTO response = leagueService.getLeagueById(leagueId);
        return ResponseEntity.ok(ApiResponse.success(response, "League retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all leagues", description = "Retrieve all leagues with pagination and sorting")
    public ResponseEntity<ApiResponse<Page<LeagueResponseDTO>>> getAllLeagues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<LeagueResponseDTO> response = leagueService.getAllLeagues(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Leagues retrieved successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search leagues", description = "Search leagues by name or sport type")
    public ResponseEntity<ApiResponse<Page<LeagueResponseDTO>>> searchLeagues(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<LeagueResponseDTO> response = leagueService.searchLeagues(query, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Search completed successfully"));
    }

    @DeleteMapping("/{leagueId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a league", description = "Soft delete a league (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteLeague(@PathVariable Long leagueId) {
        leagueService.deleteLeague(leagueId);
        return ResponseEntity.ok(ApiResponse.success(null, "League deleted successfully"));
    }
}
