package com.example.demo.enums;

/**
 * Enumeration of season statuses in the lifecycle of a season.
 */
public enum SeasonStatus {
    /**
     * Season is being drafted/created by admin.
     */
    DRAFT,
    
    /**
     * Season is scheduled but not yet started.
     */
    UPCOMING,
    
    /**
     * Season is currently in progress with ongoing matches.
     */
    ONGOING,
    
    /**
     * All matches completed, awaiting final verification and closure.
     */
    COMPLETED,
    
    /**
     * Season is closed and read-only. No modifications allowed.
     */
    CLOSED
}
