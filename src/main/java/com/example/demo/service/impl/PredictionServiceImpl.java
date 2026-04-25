package com.example.demo.service.impl;

import com.example.demo.dto.prediction.LeaguePredictionRequestDTO;
import com.example.demo.dto.prediction.LeaguePredictionResponseDTO;
import com.example.demo.dto.prediction.MatchPredictionRequestDTO;
import com.example.demo.dto.prediction.MatchPredictionResponseDTO;
import com.example.demo.entity.*;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.*;
import com.example.demo.service.PredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PredictionServiceImpl implements PredictionService {

    private final LeaguePredictionRepository leaguePredictionRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final SeasonRepository seasonRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;

    @Value("${prediction.league.lock-hours-before:4}")
    private int leagueLockHoursBefore;

    @Value("${prediction.match.lock-hours-before:1}")
    private int matchLockHoursBefore;

    @Override
    public LeaguePredictionResponseDTO submitLeaguePrediction(Long userId, LeaguePredictionRequestDTO requestDTO) {
        log.info("Submitting league prediction for user ID: {} on season ID: {}", userId, requestDTO.getSeasonId());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Season season = seasonRepository.findByIdAndDeletedFalse(requestDTO.getSeasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + requestDTO.getSeasonId()));

        Team team = teamRepository.findByIdAndDeletedFalse(requestDTO.getPredictedTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getPredictedTeamId()));

        // Validate lock time
        LocalDateTime lockTime = season.getLeaguePredictionLockTime();
        if (lockTime != null && LocalDateTime.now().isAfter(lockTime)) {
            throw new BadRequestException("League predictions are locked. Lock time was: " + lockTime);
        }

        // Validate position
        if (requestDTO.getPosition() < 1 || requestDTO.getPosition() > season.getTeamCount()) {
            throw new BadRequestException("Invalid position. Must be between 1 and " + season.getTeamCount());
        }

        // Check if user already predicted this position
        List<LeaguePrediction> existingPredictions = leaguePredictionRepository.findBySeasonIdAndUserId(season.getId(), userId);
        
        LeaguePrediction existingForPosition = existingPredictions.stream()
                .filter(p -> p.getPosition() == requestDTO.getPosition())
                .findFirst()
                .orElse(null);

        if (existingForPosition != null) {
            // Update existing prediction for this position
            existingForPosition.setPredictedTeam(team);
            LeaguePrediction updated = leaguePredictionRepository.save(existingForPosition);
            log.info("Updated league prediction ID: {}", updated.getId());
            return mapToLeaguePredictionResponseDTO(updated);
        }

        // Check if user already predicted this team for another position
        boolean teamAlreadyPredicted = existingPredictions.stream()
                .anyMatch(p -> p.getPredictedTeam().getId().equals(requestDTO.getPredictedTeamId()));

        if (teamAlreadyPredicted) {
            throw new BadRequestException("You have already predicted this team for another position");
        }

        // Create new prediction
        LeaguePrediction prediction = LeaguePrediction.builder()
                .season(season)
                .user(user)
                .predictedTeam(team)
                .position(requestDTO.getPosition())
                .build();

        LeaguePrediction saved = leaguePredictionRepository.save(prediction);
        log.info("Created league prediction ID: {}", saved.getId());
        return mapToLeaguePredictionResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaguePredictionResponseDTO getLeaguePrediction(Long userId, Long seasonId) {
        log.info("Fetching league predictions for user ID: {} and season ID: {}", userId, seasonId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season not found with ID: " + seasonId);
        }

        List<LeaguePrediction> predictions = leaguePredictionRepository.findBySeasonIdAndUserId(seasonId, userId);
        
        if (predictions.isEmpty()) {
            throw new ResourceNotFoundException("No league predictions found for user " + userId + " in season " + seasonId);
        }

        // For simplicity, return the first one (in real scenario, you might return a list or aggregate)
        return mapToLeaguePredictionResponseDTO(predictions.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaguePredictionResponseDTO> getLeaguePredictionsBySeason(Long seasonId, Pageable pageable) {
        log.info("Fetching all league predictions for season ID: {}", seasonId);

        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season not found with ID: " + seasonId);
        }

        List<LeaguePrediction> predictions = leaguePredictionRepository.findBySeasonId(seasonId);
        List<LeaguePredictionResponseDTO> dtos = predictions.stream()
                .map(this::mapToLeaguePredictionResponseDTO)
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        
        return new PageImpl<>(
                dtos.subList(start, end),
                pageable,
                dtos.size()
        );
    }

    @Override
    public MatchPredictionResponseDTO submitMatchPrediction(Long userId, MatchPredictionRequestDTO requestDTO) {
        log.info("Submitting match prediction for user ID: {} on match ID: {}", userId, requestDTO.getMatchId());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Match match = matchRepository.findByIdAndDeletedFalse(requestDTO.getMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with ID: " + requestDTO.getMatchId()));

        // Validate lock time
        LocalDateTime lockTime = match.getPredictionLockTime();
        if (lockTime != null && LocalDateTime.now().isAfter(lockTime)) {
            throw new BadRequestException("Match predictions are locked. Lock time was: " + lockTime);
        }

        // Validate predicted winner
        Team predictedWinner = null;
        if (requestDTO.getPredictedWinnerId() != null) {
            predictedWinner = teamRepository.findByIdAndDeletedFalse(requestDTO.getPredictedWinnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Predicted winner team not found with ID: " + requestDTO.getPredictedWinnerId()));

            if (!predictedWinner.getId().equals(match.getTeam1().getId()) && !predictedWinner.getId().equals(match.getTeam2().getId())) {
                throw new BadRequestException("Predicted winner must be one of the teams playing in this match");
            }
        }

        // Validate predicted toss winner
        Team predictedTossWinner = null;
        if (requestDTO.getPredictedTossWinnerId() != null) {
            predictedTossWinner = teamRepository.findByIdAndDeletedFalse(requestDTO.getPredictedTossWinnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Predicted toss winner team not found with ID: " + requestDTO.getPredictedTossWinnerId()));

            if (!predictedTossWinner.getId().equals(match.getTeam1().getId()) && !predictedTossWinner.getId().equals(match.getTeam2().getId())) {
                throw new BadRequestException("Predicted toss winner must be one of the teams playing in this match");
            }
        }

        // Validate predicted player of the match
        Player predictedPlayerOfTheMatch = null;
        if (requestDTO.getPredictedPlayerOfTheMatchId() != null) {
            predictedPlayerOfTheMatch = playerRepository.findByIdAndDeletedFalse(requestDTO.getPredictedPlayerOfTheMatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Predicted player not found with ID: " + requestDTO.getPredictedPlayerOfTheMatchId()));

            // Player must be from one of the playing teams
            if (!predictedPlayerOfTheMatch.getTeam().getId().equals(match.getTeam1().getId()) && 
                !predictedPlayerOfTheMatch.getTeam().getId().equals(match.getTeam2().getId())) {
                throw new BadRequestException("Predicted player must be from one of the teams playing in this match");
            }
        }

        // Check if prediction already exists
        MatchPrediction existingPrediction = matchPredictionRepository.findByMatchIdAndUserId(match.getId(), userId)
                .orElse(null);

        if (existingPrediction != null) {
            // Update existing prediction
            existingPrediction.setPredictedWinner(predictedWinner);
            existingPrediction.setPredictedTossWinner(predictedTossWinner);
            existingPrediction.setPredictedPlayerOfTheMatch(predictedPlayerOfTheMatch);
            
            MatchPrediction updated = matchPredictionRepository.save(existingPrediction);
            log.info("Updated match prediction ID: {}", updated.getId());
            return mapToMatchPredictionResponseDTO(updated);
        }

        // Create new prediction
        MatchPrediction prediction = MatchPrediction.builder()
                .match(match)
                .user(user)
                .predictedWinner(predictedWinner)
                .predictedTossWinner(predictedTossWinner)
                .predictedPlayerOfTheMatch(predictedPlayerOfTheMatch)
                .build();

        MatchPrediction saved = matchPredictionRepository.save(prediction);
        log.info("Created match prediction ID: {}", saved.getId());
        return mapToMatchPredictionResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchPredictionResponseDTO getMatchPrediction(Long userId, Long matchId) {
        log.info("Fetching match prediction for user ID: {} and match ID: {}", userId, matchId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found with ID: " + matchId);
        }

        MatchPrediction prediction = matchPredictionRepository.findByMatchIdAndUserId(matchId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Match prediction not found for user " + userId + " and match " + matchId));

        return mapToMatchPredictionResponseDTO(prediction);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchPredictionResponseDTO> getUserMatchPredictions(Long userId, Pageable pageable) {
        log.info("Fetching all match predictions for user ID: {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        Page<MatchPrediction> predictions = matchPredictionRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("user").get("id"), userId),
            pageable
        );

        return predictions.map(this::mapToMatchPredictionResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchPredictionResponseDTO> getMatchPredictionsByMatch(Long matchId, Pageable pageable) {
        log.info("Fetching all match predictions for match ID: {}", matchId);

        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found with ID: " + matchId);
        }

        List<MatchPrediction> predictions = matchPredictionRepository.findByMatchId(matchId);
        List<MatchPredictionResponseDTO> dtos = predictions.stream()
                .map(this::mapToMatchPredictionResponseDTO)
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        
        return new PageImpl<>(
                dtos.subList(start, end),
                pageable,
                dtos.size()
        );
    }

    private LeaguePredictionResponseDTO mapToLeaguePredictionResponseDTO(LeaguePrediction prediction) {
        return LeaguePredictionResponseDTO.builder()
                .id(prediction.getId())
                .seasonId(prediction.getSeason().getId())
                .seasonName(prediction.getSeason().getName())
                .userId(prediction.getUser().getId())
                .username(prediction.getUser().getUsername())
                .predictedTeamId(prediction.getPredictedTeam().getId())
                .predictedTeamName(prediction.getPredictedTeam().getName())
                .predictedTeamCode(prediction.getPredictedTeam().getCode())
                .position(prediction.getPosition())
                .actualPosition(prediction.getActualPosition())
                .pointsEarned(prediction.getPointsEarned())
                .isCorrect(prediction.getCorrect())
                .createdAt(prediction.getCreatedAt())
                .updatedAt(prediction.getUpdatedAt())
                .build();
    }

    private MatchPredictionResponseDTO mapToMatchPredictionResponseDTO(MatchPrediction prediction) {
        MatchPredictionResponseDTO.MatchPredictionResponseDTOBuilder builder = MatchPredictionResponseDTO.builder()
                .id(prediction.getId())
                .matchId(prediction.getMatch().getId())
                .matchName(prediction.getMatch().getName())
                .userId(prediction.getUser().getId())
                .username(prediction.getUser().getUsername())
                .pointsWinner(prediction.getPointsWinner())
                .pointsToss(prediction.getPointsToss())
                .pointsPotm(prediction.getPointsPotm())
                .totalPoints(prediction.getTotalPoints())
                .createdAt(prediction.getCreatedAt())
                .updatedAt(prediction.getUpdatedAt());

        if (prediction.getPredictedWinner() != null) {
            builder.predictedWinnerId(prediction.getPredictedWinner().getId())
                   .predictedWinnerName(prediction.getPredictedWinner().getName());
        }

        if (prediction.getPredictedTossWinner() != null) {
            builder.predictedTossWinnerId(prediction.getPredictedTossWinner().getId())
                   .predictedTossWinnerName(prediction.getPredictedTossWinner().getName());
        }

        if (prediction.getPredictedPlayerOfTheMatch() != null) {
            builder.predictedPlayerOfTheMatchId(prediction.getPredictedPlayerOfTheMatch().getId())
                   .predictedPlayerOfTheMatchName(prediction.getPredictedPlayerOfTheMatch().getName());
        }

        return builder.build();
    }
}
