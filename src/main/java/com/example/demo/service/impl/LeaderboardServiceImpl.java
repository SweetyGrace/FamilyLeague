package com.example.demo.service.impl;

import com.example.demo.dto.leaderboard.LeaderboardResponseDTO;
import com.example.demo.entity.Leaderboard;
import com.example.demo.entity.LeaguePrediction;
import com.example.demo.entity.MatchPrediction;
import com.example.demo.entity.Season;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.LeaderboardRepository;
import com.example.demo.repository.LeaguePredictionRepository;
import com.example.demo.repository.MatchPredictionRepository;
import com.example.demo.repository.MatchResultRepository;
import com.example.demo.repository.SeasonRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LeaderboardServiceImpl implements LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;
    private final LeaguePredictionRepository leaguePredictionRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final MatchResultRepository matchResultRepository;
    private final SeasonRepository seasonRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeaderboardResponseDTO> getLeaderboardBySeason(Long seasonId, Pageable pageable) {
        log.info("Fetching leaderboard for season ID: {}", seasonId);

        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season not found with ID: " + seasonId);
        }

        Page<Leaderboard> leaderboards = leaderboardRepository.findBySeasonIdOrderByRankAsc(seasonId, pageable);
        return leaderboards.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaderboardResponseDTO getUserLeaderboardPosition(Long userId, Long seasonId) {
        log.info("Fetching leaderboard position for user ID: {} in season ID: {}", userId, seasonId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season not found with ID: " + seasonId);
        }

        Leaderboard leaderboard = leaderboardRepository.findBySeasonIdAndUserId(seasonId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leaderboard entry not found for user " + userId + " in season " + seasonId));

        return mapToResponseDTO(leaderboard);
    }

    @Override
    public void calculateLeaderboard(Long seasonId) {
        log.info("Calculating leaderboard for season ID: {}", seasonId);

        Season season = seasonRepository.findByIdAndDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found with ID: " + seasonId));

        // Get all league predictions for this season
        List<LeaguePrediction> leaguePredictions = leaguePredictionRepository.findBySeasonId(seasonId);

        // Get all match predictions for this season
        List<MatchPrediction> matchPredictions = matchPredictionRepository.findBySeasonIdAndUserId(seasonId, null);

        // Score each match prediction
        for (MatchPrediction mp : matchPredictions) {
            // Get the match result for this prediction
            matchResultRepository.findByMatchId(mp.getMatch().getId()).ifPresent(result -> {
                mp.evaluate(result);
                matchPredictionRepository.save(mp);
            });
        }

        // Refetch match predictions to get updated points
        matchPredictions = matchPredictionRepository.findBySeasonIdAndUserId(seasonId, null);

        // Group by user
        Map<Long, List<LeaguePrediction>> leaguePredictionsByUser = leaguePredictions.stream()
                .collect(Collectors.groupingBy(lp -> lp.getUser().getId()));

        Map<Long, List<MatchPrediction>> matchPredictionsByUser = matchPredictions.stream()
                .collect(Collectors.groupingBy(mp -> mp.getUser().getId()));

        // Calculate points for each user
        List<LeaderboardEntry> entries = new ArrayList<>();

        // Get all users who have made predictions
        leaguePredictionsByUser.keySet().forEach(userId -> {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                int leaguePoints = calculateLeaguePoints(leaguePredictionsByUser.get(userId));
                List<MatchPrediction> userMatchPredictions = matchPredictionsByUser.getOrDefault(userId, new ArrayList<>());
                int matchPoints = calculateMatchPoints(userMatchPredictions);
                int totalPoints = leaguePoints + matchPoints;
                PredictionCounts counts = countCorrectPredictions(
                        leaguePredictionsByUser.get(userId),
                        userMatchPredictions
                );

                entries.add(new LeaderboardEntry(user, leaguePoints, matchPoints, totalPoints, counts));
            }
        });

        // Add users who only made match predictions
        matchPredictionsByUser.keySet().stream()
                .filter(userId -> !leaguePredictionsByUser.containsKey(userId))
                .forEach(userId -> {
                    User user = userRepository.findById(userId).orElse(null);
                    if (user != null) {
                        List<MatchPrediction> userMatchPredictions = matchPredictionsByUser.get(userId);
                        int matchPoints = calculateMatchPoints(userMatchPredictions);
                        PredictionCounts counts = countCorrectPredictions(
                                new ArrayList<>(),
                                userMatchPredictions
                        );

                        entries.add(new LeaderboardEntry(user, 0, matchPoints, matchPoints, counts));
                    }
                });

        // Sort by total points (descending), then by correct match predictions (descending)
        entries.sort((e1, e2) -> {
            int pointsCompare = Integer.compare(e2.totalPoints, e1.totalPoints);
            if (pointsCompare != 0) return pointsCompare;
            return Integer.compare(e2.counts.correctMatchPredictions, e1.counts.correctMatchPredictions);
        });

        // Assign ranks
        int rank = 1;
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0 && entries.get(i).totalPoints < entries.get(i - 1).totalPoints) {
                rank = i + 1;
            }
            entries.get(i).rank = rank;
        }

        // Save or update leaderboard entries
        for (LeaderboardEntry entry : entries) {
            Leaderboard existingLeaderboard = leaderboardRepository.findBySeasonIdAndUserId(seasonId, entry.user.getId())
                    .orElse(null);

            if (existingLeaderboard != null) {
                existingLeaderboard.setLeaguePredictionPoints(entry.leaguePoints);
                existingLeaderboard.setMatchPredictionPoints(entry.matchPoints);
                existingLeaderboard.setTotalPoints(entry.totalPoints);
                existingLeaderboard.setRank(entry.rank);
                existingLeaderboard.setCorrectMatchPredictions(entry.counts.correctMatchPredictions);
                existingLeaderboard.setCorrectTossPredictions(entry.counts.correctTossPredictions);
                existingLeaderboard.setCorrectPotmPredictions(entry.counts.correctPotmPredictions);
                existingLeaderboard.setTotalMatchesPredicted(entry.counts.totalMatchesPredicted);
                leaderboardRepository.save(existingLeaderboard);
            } else {
                Leaderboard newLeaderboard = Leaderboard.builder()
                        .season(season)
                        .user(entry.user)
                        .leaguePredictionPoints(entry.leaguePoints)
                        .matchPredictionPoints(entry.matchPoints)
                        .totalPoints(entry.totalPoints)
                        .rank(entry.rank)
                        .correctMatchPredictions(entry.counts.correctMatchPredictions)
                        .correctTossPredictions(entry.counts.correctTossPredictions)
                        .correctPotmPredictions(entry.counts.correctPotmPredictions)
                        .totalMatchesPredicted(entry.counts.totalMatchesPredicted)
                        .build();
                leaderboardRepository.save(newLeaderboard);
            }
        }

        log.info("Leaderboard calculation completed for season ID: {}. Processed {} entries.", seasonId, entries.size());
    }

    private int calculateLeaguePoints(List<LeaguePrediction> predictions) {
        if (predictions == null) return 0;
        return predictions.stream()
                .mapToInt(lp -> lp.getPointsEarned() != null ? lp.getPointsEarned() : 0)
                .sum();
    }

    private int calculateMatchPoints(List<MatchPrediction> predictions) {
        if (predictions == null) return 0;
        return predictions.stream()
                .mapToInt(mp -> mp.getTotalPoints() != null ? mp.getTotalPoints() : 0)
                .sum();
    }

    private PredictionCounts countCorrectPredictions(List<LeaguePrediction> leaguePredictions, List<MatchPrediction> matchPredictions) {
        int correctMatch = 0;
        int correctToss = 0;
        int correctPotm = 0;
        int totalMatches = matchPredictions != null ? matchPredictions.size() : 0;

        if (matchPredictions != null) {
            // For match predictions, count each component that earned points
            for (MatchPrediction mp : matchPredictions) {
                if (mp.getPointsWinner() != null && mp.getPointsWinner() > 0) correctMatch++;
                if (mp.getPointsToss() != null && mp.getPointsToss() > 0) correctToss++;
                if (mp.getPointsPotm() != null && mp.getPointsPotm() > 0) correctPotm++;
            }
        }

        return new PredictionCounts(correctMatch, correctToss, correctPotm, totalMatches);
    }

    private LeaderboardResponseDTO mapToResponseDTO(Leaderboard leaderboard) {
        return LeaderboardResponseDTO.builder()
                .id(leaderboard.getId())
                .seasonId(leaderboard.getSeason().getId())
                .seasonName(leaderboard.getSeason().getName())
                .userId(leaderboard.getUser().getId())
                .username(leaderboard.getUser().getUsername())
                .totalPoints(leaderboard.getTotalPoints())
                .rank(leaderboard.getRank())
                .correctMatchPredictions(leaderboard.getCorrectMatchPredictions())
                .correctTossPredictions(leaderboard.getCorrectTossPredictions())
                .correctPotmPredictions(leaderboard.getCorrectPotmPredictions())
                .createdAt(leaderboard.getCreatedAt())
                .updatedAt(leaderboard.getUpdatedAt())
                .build();
    }

    /**
     * Helper class to store leaderboard calculation data
     */
    private static class LeaderboardEntry {
        User user;
        int leaguePoints;
        int matchPoints;
        int totalPoints;
        PredictionCounts counts;
        int rank;

        LeaderboardEntry(User user, int leaguePoints, int matchPoints, int totalPoints, PredictionCounts counts) {
            this.user = user;
            this.leaguePoints = leaguePoints;
            this.matchPoints = matchPoints;
            this.totalPoints = totalPoints;
            this.counts = counts;
        }
    }

    /**
     * Helper class to store prediction count details
     */
    private static class PredictionCounts {
        int correctMatchPredictions;
        int correctTossPredictions;
        int correctPotmPredictions;
        int totalMatchesPredicted;

        PredictionCounts(int correctMatchPredictions, int correctTossPredictions, int correctPotmPredictions, int totalMatchesPredicted) {
            this.correctMatchPredictions = correctMatchPredictions;
            this.correctTossPredictions = correctTossPredictions;
            this.correctPotmPredictions = correctPotmPredictions;
            this.totalMatchesPredicted = totalMatchesPredicted;
        }
    }
}
