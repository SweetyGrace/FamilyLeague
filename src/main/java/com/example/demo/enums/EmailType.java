package com.example.demo.enums;

/**
 * Enumeration of email types/categories.
 */
public enum EmailType {
    /**
     * Reminder to submit predictions before lock time.
     */
    PREDICTION_REMINDER,
    
    /**
     * Notification that result has been updated.
     */
    RESULT_UPDATED,
    
    /**
     * Notification that leaderboard has been recalculated.
     */
    LEADERBOARD_UPDATED,
    
    /**
     * Welcome email for new user registration.
     */
    WELCOME,
    
    /**
     * Password reset email.
     */
    PASSWORD_RESET,
    
    /**
     * Custom bulk communication from admin.
     */
    ADMIN_BROADCAST,
    
    /**
     * Season started notification.
     */
    SEASON_STARTED,
    
    /**
     * Season completed notification.
     */
    SEASON_COMPLETED,
    
    /**
     * General notification.
     */
    GENERAL
}
