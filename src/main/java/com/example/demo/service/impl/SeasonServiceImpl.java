package com.example.demo.service.impl;

import com.example.demo.dto.season.SeasonRequestDTO;
import com.example.demo.dto.season.SeasonResponseDTO;
import com.example.demo.entity.League;
import com.example.demo.entity.Season;
import com.example.demo.enums.SeasonStatus;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.LeagueRepository;
import com.example.demo.repository.SeasonRepository;
import com.example.demo.service.SeasonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SeasonServiceImpl implements SeasonService {

    private final SeasonRepository seasonRepository;
    private final LeagueRepository leagueRepository;

    @Override
    public SeasonResponseDTO createSeason(SeasonRequestDTO requestDTO) {
        log.info("Creating new season: {}", requestDTO.getName());

        League league = leagueRepository.findByIdAndDeletedFalse(requestDTO.getLeagueId())
                .orElseThrow(() -> new ResourceNotFoundException("League not found with ID: " + requestDTO.getLeagueId()));

        // Validate dates
        if (requestDTO.getEndDate() != null && requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        Season season = Season.builder()
                .league(league)
                .year(requestDTO.getYear())
                .name(requestDTO.getName())
                .description(requestDTO.getDescription())
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .status(requestDTO.getStatus() != null ? SeasonStatus.valueOf(requestDTO.getStatus()) : SeasonStatus.DRAFT)
                .build();

        Season savedSeason = seasonRepository.save(season);
        log.info("Season created successfully with ID: {}", savedSeason.getId());
        return mapToResponseDTO(savedSeason);
    }

    @Override
    public SeasonResponseDTO updateSeason(Long seasonId, SeasonRequestDTO requestDTO) {
        log.info("Updating season with ID: {}", seasonId);

        Season season = seasonRepository.findByIdAndDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + seasonId));

        League league = leagueRepository.findByIdAndDeletedFalse(requestDTO.getLeagueId())
                .orElseThrow(() -> new ResourceNotFoundException("League not found with ID: " + requestDTO.getLeagueId()));

        // Validate dates
        if (requestDTO.getEndDate() != null && requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        season.setLeague(league);
        season.setYear(requestDTO.getYear());
        season.setName(requestDTO.getName());
        season.setDescription(requestDTO.getDescription());
        season.setStartDate(requestDTO.getStartDate());
        season.setEndDate(requestDTO.getEndDate());
        if (requestDTO.getStatus() != null) {
            season.setStatus(SeasonStatus.valueOf(requestDTO.getStatus()));
        }

        Season updatedSeason = seasonRepository.save(season);
        log.info("Season updated successfully: {}", seasonId);
        return mapToResponseDTO(updatedSeason);
    }

    @Override
    @Transactional(readOnly = true)
    public SeasonResponseDTO getSeasonById(Long seasonId) {
        log.info("Fetching season with ID: {}", seasonId);
        Season season = seasonRepository.findByIdAndDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + seasonId));
        return mapToResponseDTO(season);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SeasonResponseDTO> getAllSeasons(Pageable pageable) {
        log.info("Fetching all seasons with pagination: {}", pageable);
        Page<Season> seasons = seasonRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("deleted"), false),
            pageable
        );
        return seasons.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SeasonResponseDTO> getSeasonsByLeague(Long leagueId, Pageable pageable) {
        log.info("Fetching seasons for league ID: {}", leagueId);
        
        if (!leagueRepository.existsById(leagueId)) {
            throw new ResourceNotFoundException("League not found with ID: " + leagueId);
        }

        Page<Season> seasons = seasonRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.equal(root.get("deleted"), false),
                criteriaBuilder.equal(root.get("league").get("id"), leagueId)
            ),
            pageable
        );
        return seasons.map(this::mapToResponseDTO);
    }

    @Override
    public void deleteSeason(Long seasonId) {
        log.info("Deleting season with ID: {}", seasonId);
        Season season = seasonRepository.findByIdAndDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + seasonId));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        season.markAsDeleted(currentUser);
        seasonRepository.save(season);
        log.info("Season deleted successfully: {}", seasonId);
    }

    private SeasonResponseDTO mapToResponseDTO(Season season) {
        return SeasonResponseDTO.builder()
                .id(season.getId())
                .leagueId(season.getLeague().getId())
                .leagueName(season.getLeague().getName())
                .year(season.getYear())
                .name(season.getName())
                .description(season.getDescription())
                .startDate(season.getStartDate())
                .endDate(season.getEndDate())
                .leaguePredictionLockTime(season.getLeaguePredictionLockTime())
                .teamCount(season.getTeamCount())
                .matchCount(season.getMatchCount())
                .status(season.getStatus() != null ? season.getStatus().name() : null)
                .createdAt(season.getCreatedAt())
                .updatedAt(season.getUpdatedAt())
                .build();
    }
}
