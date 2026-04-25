package com.example.demo.enums;

/**
 * Enumeration of email sending statuses.
 */
public enum EmailStatus {
    /**
     * Email is queued and waiting to be sent.
     */
    PENDING,
    
    /**
     * Email was sent successfully.
     */
    SENT,
    
    /**
     * Email sending failed.
     */
    FAILED,
    
    /**
     * Email is currently being processed.
     */
    PROCESSING
}
