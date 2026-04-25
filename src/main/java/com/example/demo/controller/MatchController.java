package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.match.MatchRequestDTO;
import com.example.demo.dto.match.MatchResponseDTO;
import com.example.demo.service.MatchService;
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
 * REST Controller for Match management.
 */
@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
@Tag(name = "Match Management", description = "APIs for managing matches")
@SecurityRequirement(name = "bearerAuth")
public class MatchController {

    private final MatchService matchService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new match", description = "Create a new match (Admin only)")
    public ResponseEntity<ApiResponse<MatchResponseDTO>> createMatch(
            @Valid @RequestBody MatchRequestDTO requestDTO) {
        MatchResponseDTO response = matchService.createMatch(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Match created successfully"));
    }

    @PutMapping("/{matchId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a match", description = "Update an existing match (Admin only)")
    public ResponseEntity<ApiResponse<MatchResponseDTO>> updateMatch(
            @PathVariable Long matchId,
            @Valid @RequestBody MatchRequestDTO requestDTO) {
        MatchResponseDTO response = matchService.updateMatch(matchId, requestDTO);
        return ResponseEntity.ok(ApiResponse.success(response, "Match updated successfully"));
    }

    @GetMapping("/{matchId}")
    @Operation(summary = "Get match by ID", description = "Retrieve a specific match by its ID")
    public ResponseEntity<ApiResponse<MatchResponseDTO>> getMatchById(@PathVariable Long matchId) {
        MatchResponseDTO response = matchService.getMatchById(matchId);
        return ResponseEntity.ok(ApiResponse.success(response, "Match retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all matches", description = "Retrieve all matches with pagination and sorting")
    public ResponseEntity<ApiResponse<Page<MatchResponseDTO>>> getAllMatches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "matchDateTime") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<MatchResponseDTO> response = matchService.getAllMatches(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Matches retrieved successfully"));
    }

    @GetMapping("/season/{seasonId}")
    @Operation(summary = "Get matches by season", description = "Retrieve all matches for a specific season")
    public ResponseEntity<ApiResponse<Page<MatchResponseDTO>>> getMatchesBySeason(
            @PathVariable Long seasonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("matchDateTime").ascending());
        Page<MatchResponseDTO> response = matchService.getMatchesBySeason(seasonId, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Matches retrieved successfully"));
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming matches", description = "Retrieve all upcoming matches")
    public ResponseEntity<ApiResponse<Page<MatchResponseDTO>>> getUpcomingMatches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<MatchResponseDTO> response = matchService.getUpcomingMatches(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Upcoming matches retrieved successfully"));
    }

    @DeleteMapping("/{matchId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a match", description = "Soft delete a match (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteMatch(@PathVariable Long matchId) {
        matchService.deleteMatch(matchId);
        return ResponseEntity.ok(ApiResponse.success(null, "Match deleted successfully"));
    }
}
