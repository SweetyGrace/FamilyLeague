package com.example.demo.scheduler;

import com.example.demo.entity.*;
import com.example.demo.enums.MatchStatus;
import com.example.demo.repository.*;
import com.example.demo.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled tasks for automated notifications and reminders.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    private final MatchRepository matchRepository;
    private final SeasonRepository seasonRepository;
    private final UserRepository userRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final LeaguePredictionRepository leaguePredictionRepository;
    private final EmailService emailService;

    /**
     * Send prediction reminders 2 hours before match start.
     * Runs every 30 minutes.
     */
    @Scheduled(cron = "0 */30 * * * *") // Every 30 minutes
    public void sendMatchPredictionReminders() {
        log.info("Running scheduled task: Match prediction reminders");

        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime twoHoursLater = now.plusHours(2);

            // Find matches starting in next 2 hours that haven't locked yet
            List<Match> upcomingMatches = matchRepository.findAll().stream()
                    .filter(m -> !m.getDeleted() && m.getStatus() == MatchStatus.SCHEDULED)
                    .filter(m -> m.getStartTime().isAfter(now) && m.getStartTime().isBefore(twoHoursLater))
                    .filter(m -> !m.getPredictionsLocked())
                    .toList();

            log.info("Found {} matches for prediction reminders", upcomingMatches.size());

            for (Match match : upcomingMatches) {
                // Get users who haven't made predictions for this match
                List<User> allUsers = userRepository.findAll().stream()
                        .filter(u -> !u.getDeleted() && u.getActive())
                        .toList();

                for (User user : allUsers) {
                    boolean hasPredicted = matchPredictionRepository
                            .findByMatchIdAndUserId(match.getId(), user.getId())
                            .isPresent();

                    if (!hasPredicted) {
                        emailService.sendPredictionReminder(user, match);
                    }
                }
            }

            log.info("Match prediction reminders sent successfully");
        } catch (Exception e) {
            log.error("Error sending match prediction reminders", e);
        }
    }

    /**
     * Send league prediction reminders 1 day before lock time.
     * Runs every 6 hours.
     */
    @Scheduled(cron = "0 0 */6 * * *") // Every 6 hours
    public void sendLeaguePredictionReminders() {
        log.info("Running scheduled task: League prediction reminders");

        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime oneDayLater = now.plusDays(1);

            // Find seasons with lock time in next 24 hours
            List<Season> upcomingSeasons = seasonRepository.findAll().stream()
                    .filter(s -> !s.getDeleted())
                    .filter(s -> s.getLeaguePredictionLockTime() != null)
                    .filter(s -> s.getLeaguePredictionLockTime().isAfter(now) 
                              && s.getLeaguePredictionLockTime().isBefore(oneDayLater))
                    .toList();

            log.info("Found {} seasons for league prediction reminders", upcomingSeasons.size());

            for (Season season : upcomingSeasons) {
                List<User> allUsers = userRepository.findAll().stream()
                        .filter(u -> !u.getDeleted() && u.getActive())
                        .toList();

                for (User user : allUsers) {
                    // Check if user has made predictions for this season
                    List<LeaguePrediction> userPredictions = leaguePredictionRepository
                            .findBySeasonIdAndUserId(season.getId(), user.getId());

                    // If user hasn't predicted all positions
                    if (userPredictions.size() < season.getTeamCount()) {
                        emailService.sendLeaguePredictionReminder(user, season);
                    }
                }
            }

            log.info("League prediction reminders sent successfully");
        } catch (Exception e) {
            log.error("Error sending league prediction reminders", e);
        }
    }

    /**
     * Lock predictions for matches that have reached lock time.
     * Runs every 15 minutes.
     */
    @Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
    public void lockPredictions() {
        log.info("Running scheduled task: Lock predictions");

        try {
            LocalDateTime now = LocalDateTime.now();

            // Find matches that should be locked but aren't yet
            List<Match> matchesToLock = matchRepository.findAll().stream()
                    .filter(m -> !m.getDeleted())
                    .filter(m -> m.getStatus() == MatchStatus.SCHEDULED)
                    .filter(m -> !m.getPredictionsLocked())
                    .filter(m -> m.getPredictionLockTime() != null 
                              && m.getPredictionLockTime().isBefore(now))
                    .toList();

            if (!matchesToLock.isEmpty()) {
                log.info("Locking predictions for {} matches", matchesToLock.size());

                for (Match match : matchesToLock) {
                    match.setPredictionsLocked(true);
                    matchRepository.save(match);
                    log.info("Locked predictions for match: {}", match.getName());
                }
            }
        } catch (Exception e) {
            log.error("Error locking predictions", e);
        }
    }

    /**
     * Send weekly summary emails.
     * Runs every Sunday at 8 AM.
     */
    @Scheduled(cron = "0 0 8 * * SUN") // Every Sunday at 8 AM
    public void sendWeeklySummaries() {
        log.info("Running scheduled task: Weekly summaries");

        try {
            List<Season> activeSeasons = seasonRepository.findAll().stream()
                    .filter(s -> !s.getDeleted())
                    .filter(s -> s.getStatus().name().equals("IN_PROGRESS"))
                    .toList();

            List<User> activeUsers = userRepository.findAll().stream()
                    .filter(u -> !u.getDeleted() && u.getActive())
                    .toList();

            for (Season season : activeSeasons) {
                for (User user : activeUsers) {
                    emailService.sendWeeklySummary(user, season);
                }
            }

            log.info("Weekly summaries sent to {} users for {} seasons", 
                    activeUsers.size(), activeSeasons.size());
        } catch (Exception e) {
            log.error("Error sending weekly summaries", e);
        }
    }

    /**
     * Clean up old data and perform maintenance tasks.
     * Runs every day at 2 AM.
     */
    @Scheduled(cron = "0 0 2 * * *") // Every day at 2 AM
    public void performMaintenance() {
        log.info("Running scheduled task: System maintenance");

        try {
            // Add maintenance tasks here if needed
            // e.g., clean up old notifications, archive completed seasons, etc.
            
            log.info("System maintenance completed successfully");
        } catch (Exception e) {
            log.error("Error performing system maintenance", e);
        }
    }
}
