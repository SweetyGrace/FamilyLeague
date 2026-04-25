package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.prediction.LeaguePredictionRequestDTO;
import com.example.demo.dto.prediction.LeaguePredictionResponseDTO;
import com.example.demo.dto.prediction.MatchPredictionRequestDTO;
import com.example.demo.dto.prediction.MatchPredictionResponseDTO;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.PredictionService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Prediction management.
 * Handles both League and Match predictions.
 */
@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
@Tag(name = "Prediction Management", description = "APIs for submitting and managing predictions")
@SecurityRequirement(name = "bearerAuth")
public class PredictionController {

    private final PredictionService predictionService;

    // ============ League Predictions ============

    @PostMapping("/league")
    @Operation(summary = "Submit league prediction", description = "Submit or update league prediction for a season")
    public ResponseEntity<ApiResponse<LeaguePredictionResponseDTO>> submitLeaguePrediction(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody LeaguePredictionRequestDTO requestDTO) {
        LeaguePredictionResponseDTO response = predictionService.submitLeaguePrediction(userDetails.getId(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "League prediction submitted successfully"));
    }

    @GetMapping("/league/season/{seasonId}")
    @Operation(summary = "Get my league prediction", description = "Get current user's league prediction for a season")
    public ResponseEntity<ApiResponse<LeaguePredictionResponseDTO>> getMyLeaguePrediction(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long seasonId) {
        LeaguePredictionResponseDTO response = predictionService.getLeaguePrediction(userDetails.getId(), seasonId);
        return ResponseEntity.ok(ApiResponse.success(response, "League prediction retrieved successfully"));
    }

    @GetMapping("/league/season/{seasonId}/all")
    @Operation(summary = "Get all league predictions for a season", description = "Get all users' predictions for a season")
    public ResponseEntity<ApiResponse<Page<LeaguePredictionResponseDTO>>> getLeaguePredictionsBySeason(
            @PathVariable Long seasonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<LeaguePredictionResponseDTO> response = predictionService.getLeaguePredictionsBySeason(seasonId, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "League predictions retrieved successfully"));
    }

    // ============ Match Predictions ============

    @PostMapping("/match")
    @Operation(summary = "Submit match prediction", description = "Submit or update match prediction")
    public ResponseEntity<ApiResponse<MatchPredictionResponseDTO>> submitMatchPrediction(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MatchPredictionRequestDTO requestDTO) {
        MatchPredictionResponseDTO response = predictionService.submitMatchPrediction(userDetails.getId(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Match prediction submitted successfully"));
    }

    @GetMapping("/match/{matchId}")
    @Operation(summary = "Get my match prediction", description = "Get current user's prediction for a specific match")
    public ResponseEntity<ApiResponse<MatchPredictionResponseDTO>> getMyMatchPrediction(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long matchId) {
        MatchPredictionResponseDTO response = predictionService.getMatchPrediction(userDetails.getId(), matchId);
        return ResponseEntity.ok(ApiResponse.success(response, "Match prediction retrieved successfully"));
    }

    @GetMapping("/match/my-predictions")
    @Operation(summary = "Get all my match predictions", description = "Get all match predictions for current user")
    public ResponseEntity<ApiResponse<Page<MatchPredictionResponseDTO>>> getMyMatchPredictions(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<MatchPredictionResponseDTO> response = predictionService.getUserMatchPredictions(userDetails.getId(), pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Match predictions retrieved successfully"));
    }

    @GetMapping("/match/{matchId}/all")
    @Operation(summary = "Get all predictions for a match", description = "Get all users' predictions for a specific match")
    public ResponseEntity<ApiResponse<Page<MatchPredictionResponseDTO>>> getMatchPredictionsByMatch(
            @PathVariable Long matchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<MatchPredictionResponseDTO> response = predictionService.getMatchPredictionsByMatch(matchId, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Match predictions retrieved successfully"));
    }
}
