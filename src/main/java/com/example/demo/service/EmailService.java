package com.example.demo.service;

import com.example.demo.entity.Match;
import com.example.demo.entity.Season;
import com.example.demo.entity.User;

import java.util.List;

/**
 * Service interface for email notifications.
 */
public interface EmailService {

    /**
     * Send prediction reminder before match starts.
     */
    void sendPredictionReminder(User user, Match match);

    /**
     * Send league prediction reminder before season starts.
     */
    void sendLeaguePredictionReminder(User user, Season season);

    /**
     * Send match result notification.
     */
    void sendMatchResultNotification(User user, Match match, String result);

    /**
     * Send leaderboard update notification.
     */
    void sendLeaderboardUpdate(User user, Season season, Integer rank, Integer points);

    /**
     * Send weekly summary email.
     */
    void sendWeeklySummary(User user, Season season);

    /**
     * Send bulk emails to multiple users.
     */
    void sendBulkEmail(List<User> users, String subject, String content);
}
