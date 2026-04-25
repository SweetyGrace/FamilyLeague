# Development Guide - Completing Remaining Modules

## Overview

This guide shows you how to complete the remaining services and controllers by following the established pattern demonstrated in the Auth module.

## ✅ What's Already Complete

1. **All Entities** - User, League, Season, Team, Player, Match, Predictions, Results, Leaderboard, EmailLog
2. **All Repositories** - With pagination and search support
3. **Security Layer** - JWT, UserDetails, SecurityConfig
4. **Exception Handling** - Global exception handler, custom exceptions
5. **DTOs** - ApiResponse, Auth DTOs
6. **Complete Auth Module** - Service + Controller (working example)

## 🔧 Pattern to Follow

### 1. Create DTO (Request/Response)

**Location**: `src/main/java/com/example/demo/dto/<module>/`

```java
// Example: SeasonRequest.java
package com.example.demo.dto.season;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonRequest {
    
    @NotNull(message = "League ID is required")
    private Long leagueId;
    
    @NotNull(message = "Year is required")
    private Integer year;
    
    @NotBlank(message = "Season name is required")
    private String name;
    
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
```

```java
// Example: SeasonResponse.java
package com.example.demo.dto.season;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonResponse {
    private Long id;
    private String name;
    private Integer year;
    private String leagueName;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer teamCount;
    private Integer matchCount;
    private Boolean leaguePredictionsLocked;
}
```

### 2. Create Service Interface

**Location**: `src/main/java/com/example/demo/service/`

```java
// Example: SeasonService.java
package com.example.demo.service;

import com.example.demo.dto.season.SeasonRequest;
import com.example.demo.dto.season.SeasonResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for Season operations.
 */
public interface SeasonService {

    /**
     * Creates a new season.
     * 
     * @param request Season creation details
     * @return Created season
     */
    SeasonResponse createSeason(SeasonRequest request);

    /**
     * Gets season by ID.
     * 
     * @param id Season ID
     * @return Season details
     */
    SeasonResponse getSeasonById(Long id);

    /**
     * Lists all seasons with pagination.
     * 
     * @param pageable Pagination parameters
     * @return Page of seasons
     */
    Page<SeasonResponse> getAllSeasons(Pageable pageable);

    /**
     * Updates a season.
     * 
     * @param id Season ID
     * @param request Update details
     * @return Updated season
     */
    SeasonResponse updateSeason(Long id, SeasonRequest request);

    /**
     * Soft deletes a season.
     * 
     * @param id Season ID
     */
    void deleteSeason(Long id);

    /**
     * Closes a season (makes it read-only).
     * 
     * @param id Season ID
     */
    void closeSeason(Long id);
}
```

### 3. Create Service Implementation

**Location**: `src/main/java/com/example/demo/service/impl/`

```java
// Example: SeasonServiceImpl.java
package com.example.demo.service.impl;

import com.example.demo.dto.season.SeasonRequest;
import com.example.demo.dto.season.SeasonResponse;
import com.example.demo.entity.League;
import com.example.demo.entity.Season;
import com.example.demo.enums.SeasonStatus;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.LeagueRepository;
import com.example.demo.repository.SeasonRepository;
import com.example.demo.service.SeasonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of SeasonService.
 */
@Service
public class SeasonServiceImpl implements SeasonService {

    private static final Logger logger = LoggerFactory.getLogger(SeasonServiceImpl.class);

    @Autowired
    private SeasonRepository seasonRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    @Override
    @Transactional
    public SeasonResponse createSeason(SeasonRequest request) {
        logger.info("Creating season: {} for league: {}", request.getName(), request.getLeagueId());

        // Validate league exists
        League league = leagueRepository.findByIdAndDeletedFalse(request.getLeagueId())
                .orElseThrow(() -> new ResourceNotFoundException("League", "id", request.getLeagueId()));

        // Check for duplicate season
        if (seasonRepository.findByLeagueIdAndYear(request.getLeagueId(), request.getYear()).isPresent()) {
            throw new BadRequestException("Season already exists for this league and year");
        }

        // Create season
        Season season = Season.builder()
                .league(league)
                .year(request.getYear())
                .name(request.getName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(SeasonStatus.DRAFT)
                .build();

        season = seasonRepository.save(season);
        logger.info("Season created successfully: {} (ID: {})", season.getName(), season.getId());

        return mapToResponse(season);
    }

    @Override
    @Transactional(readOnly = true)
    public SeasonResponse getSeasonById(Long id) {
        Season season = seasonRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", "id", id));
        return mapToResponse(season);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SeasonResponse> getAllSeasons(Pageable pageable) {
        return seasonRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public SeasonResponse updateSeason(Long id, SeasonRequest request) {
        logger.info("Updating season: {}", id);

        Season season = seasonRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", "id", id));

        // Check if season is closed
        if (season.isClosed()) {
            throw new BadRequestException("Cannot update closed season");
        }

        // Update fields
        season.setName(request.getName());
        season.setDescription(request.getDescription());
        season.setStartDate(request.getStartDate());
        season.setEndDate(request.getEndDate());

        season = seasonRepository.save(season);
        logger.info("Season updated successfully: {}", season.getId());

        return mapToResponse(season);
    }

    @Override
    @Transactional
    public void deleteSeason(Long id) {
        logger.info("Soft deleting season: {}", id);

        Season season = seasonRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", "id", id));

        // Get current user (from SecurityContext)
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        
        season.markAsDeleted(currentUser);
        seasonRepository.save(season);

        logger.info("Season soft deleted: {}", id);
    }

    @Override
    @Transactional
    public void closeSeason(Long id) {
        logger.info("Closing season: {}", id);

        Season season = seasonRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", "id", id));

        if (season.isClosed()) {
            throw new BadRequestException("Season is already closed");
        }

        season.setStatus(SeasonStatus.CLOSED);
        seasonRepository.save(season);

        logger.info("Season closed successfully: {}", id);
    }

    /**
     * Maps Season entity to SeasonResponse DTO.
     */
    private SeasonResponse mapToResponse(Season season) {
        return SeasonResponse.builder()
                .id(season.getId())
                .name(season.getName())
                .year(season.getYear())
                .leagueName(season.getLeague().getName())
                .status(season.getStatus().name())
                .startDate(season.getStartDate())
                .endDate(season.getEndDate())
                .teamCount(season.getTeamCount())
                .matchCount(season.getMatchCount())
                .leaguePredictionsLocked(season.getLeaguePredictionsLocked())
                .build();
    }
}
```

### 4. Create Controller

**Location**: `src/main/java/com/example/demo/controller/`

```java
// Example: SeasonController.java
package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.dto.season.SeasonRequest;
import com.example.demo.dto.season.SeasonResponse;
import com.example.demo.service.SeasonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Season endpoints.
 */
@RestController
@RequestMapping("/api/seasons")
@Tag(name = "Seasons", description = "APIs for managing seasons")
@SecurityRequirement(name = "bearerAuth")
public class SeasonController {

    private static final Logger logger = LoggerFactory.getLogger(SeasonController.class);

    @Autowired
    private SeasonService seasonService;

    /**
     * GET /api/seasons
     * Lists all seasons with pagination and sorting.
     */
    @GetMapping
    @Operation(summary = "List all seasons", description = "Get paginated list of seasons")
    public ResponseEntity<ApiResponse<Page<SeasonResponse>>> getAllSeasons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        logger.info("GET /api/seasons - page: {}, size: {}", page, size);

        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<SeasonResponse> seasons = seasonService.getAllSeasons(pageable);
        
        return ResponseEntity.ok(ApiResponse.success(seasons, "Seasons retrieved successfully"));
    }

    /**
     * GET /api/seasons/{id}
     * Gets season by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get season by ID", description = "Retrieve season details")
    public ResponseEntity<ApiResponse<SeasonResponse>> getSeasonById(@PathVariable Long id) {
        logger.info("GET /api/seasons/{}", id);
        
        SeasonResponse season = seasonService.getSeasonById(id);
        
        return ResponseEntity.ok(ApiResponse.success(season, "Season retrieved successfully"));
    }

    /**
     * POST /api/seasons
     * Creates a new season (Admin only).
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create season", description = "Create a new season (Admin only)")
    public ResponseEntity<ApiResponse<SeasonResponse>> createSeason(
            @Valid @RequestBody SeasonRequest request) {
        
        logger.info("POST /api/seasons - Creating season: {}", request.getName());
        
        SeasonResponse season = seasonService.createSeason(request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(season, "Season created successfully"));
    }

    /**
     * PUT /api/seasons/{id}
     * Updates a season (Admin only).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update season", description = "Update season details (Admin only)")
    public ResponseEntity<ApiResponse<SeasonResponse>> updateSeason(
            @PathVariable Long id,
            @Valid @RequestBody SeasonRequest request) {
        
        logger.info("PUT /api/seasons/{} - Updating season", id);
        
        SeasonResponse season = seasonService.updateSeason(id, request);
        
        return ResponseEntity.ok(ApiResponse.success(season, "Season updated successfully"));
    }

    /**
     * DELETE /api/seasons/{id}
     * Soft deletes a season (Admin only).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete season", description = "Soft delete a season (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteSeason(@PathVariable Long id) {
        logger.info("DELETE /api/seasons/{} - Deleting season", id);
        
        seasonService.deleteSeason(id);
        
        return ResponseEntity.ok(ApiResponse.success("Season deleted successfully"));
    }

    /**
     * PUT /api/seasons/{id}/close
     * Closes a season, making it read-only (Admin only).
     */
    @PutMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Close season", description = "Close season and make it read-only (Admin only)")
    public ResponseEntity<ApiResponse<Void>> closeSeason(@PathVariable Long id) {
        logger.info("PUT /api/seasons/{}/close - Closing season", id);
        
        seasonService.closeSeason(id);
        
        return ResponseEntity.ok(ApiResponse.success("Season closed successfully"));
    }
}
```

## 📝 Checklist for Each Module

When creating a new module, follow this checklist:

- [ ] Create Request DTO with validation annotations
- [ ] Create Response DTO with all necessary fields
- [ ] Create Service interface with method signatures
- [ ] Create Service implementation with business logic
- [ ] Add logging at INFO level for important operations
- [ ] Use `@Transactional` appropriately (readOnly for queries)
- [ ] Throw appropriate exceptions (ResourceNotFoundException, BadRequestException)
- [ ] Create Controller with REST endpoints
- [ ] Add `@PreAuthorize` for role-based access
- [ ] Add Swagger annotations for documentation
- [ ] Include pagination parameters where applicable
- [ ] Map entities to DTOs (never expose entities directly)
- [ ] Test endpoints using Swagger UI or Postman

## 🎯 Modules to Complete

Following the above pattern, complete these modules:

1. **League Module** (LeagueService, LeagueController)
2. **Team Module** (TeamService, TeamController)
3. **Player Module** (PlayerService, PlayerController)
4. **Match Module** (MatchService, MatchController)
5. **Prediction Module** (PredictionService, PredictionController)
6. **Result Module** (ResultService, ResultController)
7. **Leaderboard Module** (LeaderboardService, LeaderboardController)
8. **Email Module** (EmailService, scheduled jobs)

## 🚀 Quick Tips

### Pagination Parameters
```java
@RequestParam(defaultValue = "0") int page,
@RequestParam(defaultValue = "20") int size,
@RequestParam(defaultValue = "id") String sortBy,
@RequestParam(defaultValue = "DESC") String sortDir
```

### Getting Current User
```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String username = auth.getName();
CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
Long userId = userDetails.getId();
```

### Common Validation Annotations
- `@NotBlank` - String must not be null or empty
- `@NotNull` - Field must not be null
- `@Email` - Must be valid email format
- `@Size(min=, max=)` - String/Collection size constraints
- `@Min`, `@Max` - Numeric constraints
- `@Past`, `@Future` - Date constraints

### Logging Best Practices
```java
logger.info("Starting operation X for user: {}", username);    // INFO: Important business events
logger.debug("Processing data: {}", data);                     // DEBUG: Detailed debugging info
logger.warn("Potential issue detected: {}", issue);            // WARN: Non-critical issues
logger.error("Operation failed: {}", exception.getMessage());  // ERROR: Failures and exceptions
```

## 📚 Additional Resources

- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- Spring Security: https://spring.io/projects/spring-security
- OpenAPI/Swagger: https://springdoc.org/
- Bean Validation: https://beanvalidation.org/

## ✅ Testing Your Module

After creating a module:

1. Start the application
2. Go to Swagger UI: http://localhost:8080/swagger-ui.html
3. First, register and login to get JWT token
4. Click "Authorize" button, enter: `Bearer <your-token>`
5. Test your CRUD endpoints
6. Verify error handling (try invalid inputs)
7. Check logs in console and log file

---

**Remember**: The Auth module is a working example - refer to it whenever you're unsure how to implement something!
