package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.team.TeamRequestDTO;
import com.example.demo.dto.team.TeamResponseDTO;
import com.example.demo.service.TeamService;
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
 * REST Controller for Team management.
 */
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@Tag(name = "Team Management", description = "APIs for managing teams")
@SecurityRequirement(name = "bearerAuth")
public class TeamController {

    private final TeamService teamService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new team", description = "Create a new team (Admin only)")
    public ResponseEntity<ApiResponse<TeamResponseDTO>> createTeam(
            @Valid @RequestBody TeamRequestDTO requestDTO) {
        TeamResponseDTO response = teamService.createTeam(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Team created successfully"));
    }

    @PutMapping("/{teamId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a team", description = "Update an existing team (Admin only)")
    public ResponseEntity<ApiResponse<TeamResponseDTO>> updateTeam(
            @PathVariable Long teamId,
            @Valid @RequestBody TeamRequestDTO requestDTO) {
        TeamResponseDTO response = teamService.updateTeam(teamId, requestDTO);
        return ResponseEntity.ok(ApiResponse.success(response, "Team updated successfully"));
    }

    @GetMapping("/{teamId}")
    @Operation(summary = "Get team by ID", description = "Retrieve a specific team by its ID")
    public ResponseEntity<ApiResponse<TeamResponseDTO>> getTeamById(@PathVariable Long teamId) {
        TeamResponseDTO response = teamService.getTeamById(teamId);
        return ResponseEntity.ok(ApiResponse.success(response, "Team retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all teams", description = "Retrieve all teams with pagination and sorting")
    public ResponseEntity<ApiResponse<Page<TeamResponseDTO>>> getAllTeams(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<TeamResponseDTO> response = teamService.getAllTeams(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Teams retrieved successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search teams", description = "Search teams by name or code")
    public ResponseEntity<ApiResponse<Page<TeamResponseDTO>>> searchTeams(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<TeamResponseDTO> response = teamService.searchTeams(query, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Search completed successfully"));
    }

    @DeleteMapping("/{teamId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a team", description = "Soft delete a team (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable Long teamId) {
        teamService.deleteTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success(null, "Team deleted successfully"));
    }
}
