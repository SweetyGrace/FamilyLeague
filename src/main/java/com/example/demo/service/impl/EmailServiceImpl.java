package com.example.demo.service.impl;

import com.example.demo.entity.Match;
import com.example.demo.entity.Season;
import com.example.demo.entity.User;
import com.example.demo.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Implementation of EmailService for sending notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@predictionengine.com}")
    private String fromEmail;

    @Value("${app.notification.enabled:true}")
    private boolean notificationsEnabled;

    @Override
    public void sendPredictionReminder(User user, Match match) {
        if (!user.getEmailNotificationsEnabled() || !notificationsEnabled) {
            log.debug("Email notifications disabled for user: {}", user.getUsername());
            return;
        }

        try {
            String subject = "⏰ Prediction Reminder: " + match.getName();
            String content = String.format(
                    "Hi %s,\n\n" +
                    "Don't forget to submit your prediction for:\n\n" +
                    "Match: %s\n" +
                    "Teams: %s vs %s\n" +
                    "Venue: %s\n" +
                    "Start Time: %s\n" +
                    "Prediction Lock Time: %s\n\n" +
                    "Login now to make your predictions!\n\n" +
                    "Good luck!\n" +
                    "Prediction Engine Team",
                    user.getAvatarName(),
                    match.getName(),
                    match.getTeam1().getName(),
                    match.getTeam2().getName(),
                    match.getVenue(),
                    match.getStartTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")),
                    match.getPredictionLockTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))
            );

            sendEmail(user.getEmail(), subject, content);
            log.info("Sent prediction reminder to user: {} for match: {}", user.getUsername(), match.getId());
        } catch (Exception e) {
            log.error("Failed to send prediction reminder to user: {}", user.getUsername(), e);
        }
    }

    @Override
    public void sendLeaguePredictionReminder(User user, Season season) {
        if (!user.getEmailNotificationsEnabled() || !notificationsEnabled) {
            return;
        }

        try {
            String subject = "🏆 League Prediction Reminder: " + season.getName();
            String content = String.format(
                    "Hi %s,\n\n" +
                    "The %s is starting soon!\n\n" +
                    "Season: %s\n" +
                    "Start Date: %s\n" +
                    "League Prediction Lock Time: %s\n\n" +
                    "Submit your predictions for the final team standings now!\n" +
                    "Predict which teams will finish at positions 1 to %d.\n\n" +
                    "Don't miss out on bonus points!\n\n" +
                    "Best regards,\n" +
                    "Prediction Engine Team",
                    user.getAvatarName(),
                    season.getLeague().getName(),
                    season.getName(),
                    season.getStartDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                    season.getLeaguePredictionLockTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")),
                    season.getTeamCount()
            );

            sendEmail(user.getEmail(), subject, content);
            log.info("Sent league prediction reminder to user: {} for season: {}", user.getUsername(), season.getId());
        } catch (Exception e) {
            log.error("Failed to send league prediction reminder to user: {}", user.getUsername(), e);
        }
    }

    @Override
    public void sendMatchResultNotification(User user, Match match, String result) {
        if (!user.getEmailNotificationsEnabled() || !notificationsEnabled) {
            return;
        }

        try {
            String subject = "📊 Match Result: " + match.getName();
            String content = String.format(
                    "Hi %s,\n\n" +
                    "Match Result Update:\n\n" +
                    "Match: %s\n" +
                    "%s\n\n" +
                    "Check your prediction accuracy and updated leaderboard position!\n\n" +
                    "Login to view details.\n\n" +
                    "Regards,\n" +
                    "Prediction Engine Team",
                    user.getAvatarName(),
                    match.getName(),
                    result
            );

            sendEmail(user.getEmail(), subject, content);
            log.info("Sent match result notification to user: {}", user.getUsername());
        } catch (Exception e) {
            log.error("Failed to send match result notification to user: {}", user.getUsername(), e);
        }
    }

    @Override
    public void sendLeaderboardUpdate(User user, Season season, Integer rank, Integer points) {
        if (!user.getEmailNotificationsEnabled() || !notificationsEnabled) {
            return;
        }

        try {
            String rankEmoji = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : "📊";
            String subject = rankEmoji + " Leaderboard Update: " + season.getName();
            String content = String.format(
                    "Hi %s,\n\n" +
                    "Your leaderboard position has been updated!\n\n" +
                    "Season: %s\n" +
                    "Current Rank: %s #%d\n" +
                    "Total Points: %d\n\n" +
                    "%s\n\n" +
                    "Keep predicting to climb the leaderboard!\n\n" +
                    "Best of luck,\n" +
                    "Prediction Engine Team",
                    user.getAvatarName(),
                    season.getName(),
                    rankEmoji,
                    rank,
                    points,
                    rank <= 3 ? "🎉 Congratulations! You're in the top 3!" : "Keep going! You can do it!"
            );

            sendEmail(user.getEmail(), subject, content);
            log.info("Sent leaderboard update to user: {} - Rank: {}", user.getUsername(), rank);
        } catch (Exception e) {
            log.error("Failed to send leaderboard update to user: {}", user.getUsername(), e);
        }
    }

    @Override
    public void sendWeeklySummary(User user, Season season) {
        if (!user.getEmailNotificationsEnabled() || !notificationsEnabled) {
            return;
        }

        try {
            String subject = "📈 Weekly Summary: " + season.getName();
            String content = String.format(
                    "Hi %s,\n\n" +
                    "Here's your weekly summary for %s:\n\n" +
                    "This week's matches have been completed!\n" +
                    "Check your prediction accuracy and leaderboard position.\n\n" +
                    "Upcoming matches are now open for predictions.\n\n" +
                    "Login to view detailed statistics and make new predictions!\n\n" +
                    "Have a great week ahead!\n" +
                    "Prediction Engine Team",
                    user.getAvatarName(),
                    season.getName()
            );

            sendEmail(user.getEmail(), subject, content);
            log.info("Sent weekly summary to user: {}", user.getUsername());
        } catch (Exception e) {
            log.error("Failed to send weekly summary to user: {}", user.getUsername(), e);
        }
    }

    @Override
    public void sendBulkEmail(List<User> users, String subject, String content) {
        if (!notificationsEnabled) {
            log.warn("Notifications are disabled. Bulk email not sent.");
            return;
        }

        users.stream()
                .filter(user -> user.getEmailNotificationsEnabled())
                .forEach(user -> {
                    try {
                        sendEmail(user.getEmail(), subject, content);
                    } catch (Exception e) {
                        log.error("Failed to send bulk email to user: {}", user.getUsername(), e);
                    }
                });

        log.info("Sent bulk email to {} users", users.size());
    }

    /**
     * Helper method to send email using JavaMailSender.
     */
    private void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);

        mailSender.send(message);
    }
}
