package com.example.demo.enums;

/**
 * Enumeration of match statuses.
 */
public enum MatchStatus {
    /**
     * Match is scheduled but not yet started.
     */
    SCHEDULED,
    
    /**
     * Match is currently in progress.
     */
    ONGOING,
    
    /**
     * Match has been completed.
     */
    COMPLETED,
    
    /**
     * Match was cancelled.
     */
    CANCELLED,
    
    /**
     * Match was abandoned (e.g., due to weather).
     */
    ABANDONED
}
