package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.leaderboard.LeaderboardResponseDTO;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Leaderboard.
 * Provides ranking and points information.
 */
@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard", description = "APIs for viewing rankings and points")
@SecurityRequirement(name = "bearerAuth")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/season/{seasonId}")
    @Operation(summary = "Get leaderboard for season", description = "Get complete leaderboard rankings for a season")
    public ResponseEntity<ApiResponse<Page<LeaderboardResponseDTO>>> getLeaderboardBySeason(
            @PathVariable Long seasonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<LeaderboardResponseDTO> response = leaderboardService.getLeaderboardBySeason(seasonId, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Leaderboard retrieved successfully"));
    }

    @GetMapping("/season/{seasonId}/my-position")
    @Operation(summary = "Get my position in leaderboard", description = "Get current user's rank and points in a season")
    public ResponseEntity<ApiResponse<LeaderboardResponseDTO>> getMyLeaderboardPosition(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long seasonId) {

        LeaderboardResponseDTO response = leaderboardService.getUserLeaderboardPosition(userDetails.getId(), seasonId);
        return ResponseEntity.ok(ApiResponse.success(response, "Position retrieved successfully"));
    }

    @PostMapping("/season/{seasonId}/calculate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Calculate leaderboard", description = "Recalculate leaderboard for a season (Admin only)")
    public ResponseEntity<ApiResponse<Void>> calculateLeaderboard(@PathVariable Long seasonId) {
        leaderboardService.calculateLeaderboard(seasonId);
        return ResponseEntity.ok(ApiResponse.success(null, "Leaderboard calculated successfully"));
    }
}
