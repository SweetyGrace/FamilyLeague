package com.example.demo.service.impl;

import com.example.demo.dto.match.MatchResultRequestDTO;
import com.example.demo.dto.match.MatchResultResponseDTO;
import com.example.demo.entity.Match;
import com.example.demo.entity.MatchResult;
import com.example.demo.entity.Player;
import com.example.demo.entity.Team;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MatchRepository;
import com.example.demo.repository.MatchResultRepository;
import com.example.demo.repository.PlayerRepository;
import com.example.demo.repository.TeamRepository;
import com.example.demo.service.MatchResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Match Result operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MatchResultServiceImpl implements MatchResultService {

    private final MatchResultRepository matchResultRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;

    @Override
    public MatchResultResponseDTO createMatchResult(MatchResultRequestDTO requestDTO) {
        log.info("Creating match result for match ID: {}", requestDTO.getMatchId());

        // Check if result already exists for this match
        if (matchResultRepository.existsByMatchIdAndDeletedFalse(requestDTO.getMatchId())) {
            throw new BadRequestException("Match result already exists for this match");
        }

        // Fetch match
        Match match = matchRepository.findById(requestDTO.getMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        MatchResult matchResult = new MatchResult();
        matchResult.setMatch(match);
        
        // Set winner
        if (requestDTO.getWinnerId() != null) {
            Team winner = teamRepository.findById(requestDTO.getWinnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Winner team not found"));
            matchResult.setWinner(winner);
        }

        // Set toss winner
        if (requestDTO.getTossWinnerId() != null) {
            Team tossWinner = teamRepository.findById(requestDTO.getTossWinnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Toss winner team not found"));
            matchResult.setTossWinner(tossWinner);
        }

        // Set player of the match
        if (requestDTO.getPlayerOfTheMatchId() != null) {
            Player potm = playerRepository.findById(requestDTO.getPlayerOfTheMatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Player not found"));
            matchResult.setPlayerOfTheMatch(potm);
        }

        matchResult.setIsTied(requestDTO.getIsTied() != null ? requestDTO.getIsTied() : false);
        matchResult.setTeam1Score(requestDTO.getTeam1Score());
        matchResult.setTeam2Score(requestDTO.getTeam2Score());
        matchResult.setResultSummary(requestDTO.getResultSummary());
        matchResult.setNotes(requestDTO.getNotes());

        MatchResult saved = matchResultRepository.save(matchResult);
        log.info("Match result created successfully with ID: {}", saved.getId());

        return mapToResponseDTO(saved);
    }

    @Override
    public MatchResultResponseDTO updateMatchResult(Long resultId, MatchResultRequestDTO requestDTO) {
        log.info("Updating match result ID: {}", resultId);

        MatchResult matchResult = matchResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Match result not found"));

        // Update winner
        if (requestDTO.getWinnerId() != null) {
            Team winner = teamRepository.findById(requestDTO.getWinnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Winner team not found"));
            matchResult.setWinner(winner);
        } else {
            matchResult.setWinner(null);
        }

        // Update toss winner
        if (requestDTO.getTossWinnerId() != null) {
            Team tossWinner = teamRepository.findById(requestDTO.getTossWinnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Toss winner team not found"));
            matchResult.setTossWinner(tossWinner);
        } else {
            matchResult.setTossWinner(null);
        }

        // Update player of the match
        if (requestDTO.getPlayerOfTheMatchId() != null) {
            Player potm = playerRepository.findById(requestDTO.getPlayerOfTheMatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Player not found"));
            matchResult.setPlayerOfTheMatch(potm);
        } else {
            matchResult.setPlayerOfTheMatch(null);
        }

        matchResult.setIsTied(requestDTO.getIsTied() != null ? requestDTO.getIsTied() : false);
        matchResult.setTeam1Score(requestDTO.getTeam1Score());
        matchResult.setTeam2Score(requestDTO.getTeam2Score());
        matchResult.setResultSummary(requestDTO.getResultSummary());
        matchResult.setNotes(requestDTO.getNotes());

        MatchResult updated = matchResultRepository.save(matchResult);
        log.info("Match result updated successfully");

        return mapToResponseDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResultResponseDTO getMatchResultById(Long resultId) {
        log.info("Fetching match result by ID: {}", resultId);

        MatchResult matchResult = matchResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Match result not found"));

        return mapToResponseDTO(matchResult);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResultResponseDTO getMatchResultByMatchId(Long matchId) {
        log.info("Fetching match result by match ID: {}", matchId);

        MatchResult matchResult = matchResultRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match result not found for this match"));

        return mapToResponseDTO(matchResult);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchResultResponseDTO> getAllMatchResults(Pageable pageable) {
        log.info("Fetching all match results with pagination");

        return matchResultRepository.findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    @Override
    public void deleteMatchResult(Long resultId) {
        log.info("Deleting match result ID: {}", resultId);

        MatchResult matchResult = matchResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Match result not found"));

        matchResult.setDeleted(true);
        matchResultRepository.save(matchResult);

        log.info("Match result deleted successfully");
    }

    /**
     * Maps MatchResult entity to response DTO.
     */
    private MatchResultResponseDTO mapToResponseDTO(MatchResult matchResult) {
        return MatchResultResponseDTO.builder()
                .id(matchResult.getId())
                .matchId(matchResult.getMatch().getId())
                .matchName(matchResult.getMatch().getName())
                .winnerId(matchResult.getWinner() != null ? matchResult.getWinner().getId() : null)
                .winnerName(matchResult.getWinner() != null ? matchResult.getWinner().getName() : null)
                .tossWinnerId(matchResult.getTossWinner() != null ? matchResult.getTossWinner().getId() : null)
                .tossWinnerName(matchResult.getTossWinner() != null ? matchResult.getTossWinner().getName() : null)
                .playerOfTheMatchId(matchResult.getPlayerOfTheMatch() != null ? matchResult.getPlayerOfTheMatch().getId() : null)
                .playerOfTheMatchName(matchResult.getPlayerOfTheMatch() != null ? matchResult.getPlayerOfTheMatch().getName() : null)
                .isTied(matchResult.getIsTied())
                .team1Score(matchResult.getTeam1Score())
                .team2Score(matchResult.getTeam2Score())
                .resultSummary(matchResult.getResultSummary())
                .notes(matchResult.getNotes())
                .pointsCalculated(matchResult.getPointsCalculated())
                .createdAt(matchResult.getCreatedAt())
                .createdBy(matchResult.getCreatedBy())
                .updatedAt(matchResult.getUpdatedAt())
                .updatedBy(matchResult.getUpdatedBy())
                .build();
    }
}
