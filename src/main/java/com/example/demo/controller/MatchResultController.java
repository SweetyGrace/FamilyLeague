package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.match.MatchResultRequestDTO;
import com.example.demo.dto.match.MatchResultResponseDTO;
import com.example.demo.service.MatchResultService;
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
 * REST Controller for Match Result management.
 * Allows admins to submit actual match outcomes for scoring predictions.
 */
@RestController
@RequestMapping("/api/match-results")
@RequiredArgsConstructor
@Tag(name = "Match Result Management", description = "APIs for managing match results (Admin only)")
@SecurityRequirement(name = "bearerAuth")
public class MatchResultController {

    private final MatchResultService matchResultService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create match result", description = "Submit actual match results (Admin only)")
    public ResponseEntity<ApiResponse<MatchResultResponseDTO>> createMatchResult(
            @Valid @RequestBody MatchResultRequestDTO requestDTO) {
        MatchResultResponseDTO response = matchResultService.createMatchResult(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Match result created successfully"));
    }

    @PutMapping("/{resultId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update match result", description = "Update existing match result (Admin only)")
    public ResponseEntity<ApiResponse<MatchResultResponseDTO>> updateMatchResult(
            @PathVariable Long resultId,
            @Valid @RequestBody MatchResultRequestDTO requestDTO) {
        MatchResultResponseDTO response = matchResultService.updateMatchResult(resultId, requestDTO);
        return ResponseEntity.ok(ApiResponse.success(response, "Match result updated successfully"));
    }

    @GetMapping("/{resultId}")
    @Operation(summary = "Get match result by ID", description = "Retrieve a specific match result by its ID")
    public ResponseEntity<ApiResponse<MatchResultResponseDTO>> getMatchResultById(@PathVariable Long resultId) {
        MatchResultResponseDTO response = matchResultService.getMatchResultById(resultId);
        return ResponseEntity.ok(ApiResponse.success(response, "Match result retrieved successfully"));
    }

    @GetMapping("/match/{matchId}")
    @Operation(summary = "Get match result by match ID", description = "Retrieve match result for a specific match")
    public ResponseEntity<ApiResponse<MatchResultResponseDTO>> getMatchResultByMatchId(@PathVariable Long matchId) {
        MatchResultResponseDTO response = matchResultService.getMatchResultByMatchId(matchId);
        return ResponseEntity.ok(ApiResponse.success(response, "Match result retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all match results", description = "Retrieve all match results with pagination")
    public ResponseEntity<ApiResponse<Page<MatchResultResponseDTO>>> getAllMatchResults(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<MatchResultResponseDTO> response = matchResultService.getAllMatchResults(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Match results retrieved successfully"));
    }

    @DeleteMapping("/{resultId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete match result", description = "Soft delete a match result (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteMatchResult(@PathVariable Long resultId) {
        matchResultService.deleteMatchResult(resultId);
        return ResponseEntity.ok(ApiResponse.success("Match result deleted successfully"));
    }
}
