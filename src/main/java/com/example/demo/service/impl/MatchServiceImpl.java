package com.example.demo.service.impl;

import com.example.demo.dto.match.MatchRequestDTO;
import com.example.demo.dto.match.MatchResponseDTO;
import com.example.demo.entity.Match;
import com.example.demo.entity.Season;
import com.example.demo.entity.Team;
import com.example.demo.enums.MatchStatus;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MatchRepository;
import com.example.demo.repository.SeasonRepository;
import com.example.demo.repository.TeamRepository;
import com.example.demo.service.MatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final SeasonRepository seasonRepository;
    private final TeamRepository teamRepository;

    @Value("${prediction.match.lock-hours-before:1}")
    private int matchLockHoursBefore;

    @Override
    public MatchResponseDTO createMatch(MatchRequestDTO requestDTO) {
        log.info("Creating new match: {}", requestDTO.getName());

        Season season = seasonRepository.findByIdAndDeletedFalse(requestDTO.getSeasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + requestDTO.getSeasonId()));

        Team team1 = teamRepository.findByIdAndDeletedFalse(requestDTO.getTeam1Id())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getTeam1Id()));

        Team team2 = teamRepository.findByIdAndDeletedFalse(requestDTO.getTeam2Id())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getTeam2Id()));

        if (requestDTO.getTeam1Id().equals(requestDTO.getTeam2Id())) {
            throw new BadRequestException("Team 1 and Team 2 must be different");
        }

        LocalDateTime predictionLockTime = requestDTO.getStartTime().minusHours(matchLockHoursBefore);

        Match match = Match.builder()
                .season(season)
                .matchNumber(requestDTO.getMatchNumber())
                .name(requestDTO.getName())
                .team1(team1)
                .team2(team2)
                .startTime(requestDTO.getStartTime())
                .venue(requestDTO.getVenue())
                .predictionLockTime(predictionLockTime)
                .status(requestDTO.getStatus() != null ? MatchStatus.valueOf(requestDTO.getStatus()) : MatchStatus.SCHEDULED)
                .predictionsLocked(LocalDateTime.now().isAfter(predictionLockTime))
                .build();

        Match savedMatch = matchRepository.save(match);
        log.info("Match created successfully with ID: {}", savedMatch.getId());
        return mapToResponseDTO(savedMatch);
    }

    @Override
    public MatchResponseDTO updateMatch(Long matchId, MatchRequestDTO requestDTO) {
        log.info("Updating match with ID: {}", matchId);

        Match match = matchRepository.findByIdAndDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with ID: " + matchId));

        Season season = seasonRepository.findByIdAndDeletedFalse(requestDTO.getSeasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + requestDTO.getSeasonId()));

        Team team1 = teamRepository.findByIdAndDeletedFalse(requestDTO.getTeam1Id())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getTeam1Id()));

        Team team2 = teamRepository.findByIdAndDeletedFalse(requestDTO.getTeam2Id())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getTeam2Id()));

        if (requestDTO.getTeam1Id().equals(requestDTO.getTeam2Id())) {
            throw new BadRequestException("Team 1 and Team 2 must be different");
        }

        LocalDateTime predictionLockTime = requestDTO.getStartTime().minusHours(matchLockHoursBefore);

        match.setSeason(season);
        match.setMatchNumber(requestDTO.getMatchNumber());
        match.setName(requestDTO.getName());
        match.setTeam1(team1);
        match.setTeam2(team2);
        match.setStartTime(requestDTO.getStartTime());
        match.setVenue(requestDTO.getVenue());
        match.setPredictionLockTime(predictionLockTime);
        if (requestDTO.getStatus() != null) {
            match.setStatus(MatchStatus.valueOf(requestDTO.getStatus()));
        }
        match.setPredictionsLocked(LocalDateTime.now().isAfter(predictionLockTime));

        Match updatedMatch = matchRepository.save(match);
        log.info("Match updated successfully: {}", matchId);
        return mapToResponseDTO(updatedMatch);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResponseDTO getMatchById(Long matchId) {
        log.info("Fetching match with ID: {}", matchId);
        Match match = matchRepository.findByIdAndDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with ID: " + matchId));
        return mapToResponseDTO(match);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchResponseDTO> getAllMatches(Pageable pageable) {
        log.info("Fetching all matches with pagination: {}", pageable);
        Page<Match> matches = matchRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("deleted"), false),
            pageable
        );
        return matches.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchResponseDTO> getMatchesBySeason(Long seasonId, Pageable pageable) {
        log.info("Fetching matches for season ID: {}", seasonId);

        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season not found with ID: " + seasonId);
        }

        Page<Match> matches = matchRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.equal(root.get("deleted"), false),
                criteriaBuilder.equal(root.get("season").get("id"), seasonId)
            ),
            pageable
        );
        return matches.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchResponseDTO> getUpcomingMatches(Pageable pageable) {
        log.info("Fetching upcoming matches");
        LocalDateTime now = LocalDateTime.now();

        Page<Match> matches = matchRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.equal(root.get("deleted"), false),
                criteriaBuilder.greaterThanOrEqualTo(root.get("startTime"), now),
                criteriaBuilder.equal(root.get("status"), MatchStatus.SCHEDULED)
            ),
            pageable
        );
        return matches.map(this::mapToResponseDTO);
    }

    @Override
    public void deleteMatch(Long matchId) {
        log.info("Deleting match with ID: {}", matchId);
        Match match = matchRepository.findByIdAndDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with ID: " + matchId));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        match.markAsDeleted(currentUser);
        matchRepository.save(match);
        log.info("Match deleted successfully: {}", matchId);
    }

    private MatchResponseDTO mapToResponseDTO(Match match) {
        return MatchResponseDTO.builder()
                .id(match.getId())
                .seasonId(match.getSeason().getId())
                .seasonName(match.getSeason().getName())
                .matchNumber(match.getMatchNumber())
                .name(match.getName())
                .team1Id(match.getTeam1().getId())
                .team1Name(match.getTeam1().getName())
                .team1Code(match.getTeam1().getCode())
                .team2Id(match.getTeam2().getId())
                .team2Name(match.getTeam2().getName())
                .team2Code(match.getTeam2().getCode())
                .startTime(match.getStartTime())
                .venue(match.getVenue())
                .predictionLockTime(match.getPredictionLockTime())
                .status(match.getStatus() != null ? match.getStatus().name() : null)
                .createdAt(match.getCreatedAt())
                .updatedAt(match.getUpdatedAt())
                .build();
    }
}
