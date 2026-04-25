package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.season.SeasonRequestDTO;
import com.example.demo.dto.season.SeasonResponseDTO;
import com.example.demo.service.SeasonService;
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
 * REST Controller for Season management.
 */
@RestController
@RequestMapping("/api/seasons")
@RequiredArgsConstructor
@Tag(name = "Season Management", description = "APIs for managing league seasons")
@SecurityRequirement(name = "bearerAuth")
public class SeasonController {

    private final SeasonService seasonService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new season", description = "Create a new season for a league (Admin only)")
    public ResponseEntity<ApiResponse<SeasonResponseDTO>> createSeason(
            @Valid @RequestBody SeasonRequestDTO requestDTO) {
        SeasonResponseDTO response = seasonService.createSeason(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Season created successfully"));
    }

    @PutMapping("/{seasonId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a season", description = "Update an existing season (Admin only)")
    public ResponseEntity<ApiResponse<SeasonResponseDTO>> updateSeason(
            @PathVariable Long seasonId,
            @Valid @RequestBody SeasonRequestDTO requestDTO) {
        SeasonResponseDTO response = seasonService.updateSeason(seasonId, requestDTO);
        return ResponseEntity.ok(ApiResponse.success(response, "Season updated successfully"));
    }

    @GetMapping("/{seasonId}")
    @Operation(summary = "Get season by ID", description = "Retrieve a specific season by its ID")
    public ResponseEntity<ApiResponse<SeasonResponseDTO>> getSeasonById(@PathVariable Long seasonId) {
        SeasonResponseDTO response = seasonService.getSeasonById(seasonId);
        return ResponseEntity.ok(ApiResponse.success(response, "Season retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all seasons", description = "Retrieve all seasons with pagination and sorting")
    public ResponseEntity<ApiResponse<Page<SeasonResponseDTO>>> getAllSeasons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<SeasonResponseDTO> response = seasonService.getAllSeasons(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Seasons retrieved successfully"));
    }

    @GetMapping("/league/{leagueId}")
    @Operation(summary = "Get seasons by league", description = "Retrieve all seasons for a specific league")
    public ResponseEntity<ApiResponse<Page<SeasonResponseDTO>>> getSeasonsByLeague(
            @PathVariable Long leagueId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("startDate").descending());
        Page<SeasonResponseDTO> response = seasonService.getSeasonsByLeague(leagueId, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Seasons retrieved successfully"));
    }

    @DeleteMapping("/{seasonId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a season", description = "Soft delete a season (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteSeason(@PathVariable Long seasonId) {
        seasonService.deleteSeason(seasonId);
        return ResponseEntity.ok(ApiResponse.success(null, "Season deleted successfully"));
    }
}
