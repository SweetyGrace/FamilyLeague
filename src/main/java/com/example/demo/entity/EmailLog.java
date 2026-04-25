package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import com.example.demo.enums.EmailStatus;
import com.example.demo.enums.EmailType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity representing an email notification sent by the system.
 * Tracks all emails with metadata for audit and retry purposes.
 */
@Entity
@Table(name = "email_logs",
       indexes = {
           @Index(name = "idx_email_log_recipient", columnList = "recipient_email"),
           @Index(name = "idx_email_log_status", columnList = "status"),
           @Index(name = "idx_email_log_type", columnList = "email_type"),
           @Index(name = "idx_email_log_sent_at", columnList = "sent_at"),
           @Index(name = "idx_email_log_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User to whom the email was sent (optional, null for bulk emails).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_email_log_user"))
    private User user;

    /**
     * Recipient's email address.
     */
    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid recipient email format")
    @Column(name = "recipient_email", nullable = false, length = 100)
    private String recipientEmail;

    /**
     * Type/category of the email.
     */
    @NotNull(message = "Email type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "email_type", nullable = false, length = 50)
    private EmailType emailType;

    /**
     * Email subject line.
     */
    @NotBlank(message = "Subject is required")
    @Size(max = 500, message = "Subject must not exceed 500 characters")
    @Column(name = "subject", nullable = false, length = 500)
    private String subject;

    /**
     * Email body content.
     */
    @NotBlank(message = "Body is required")
    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String body;

    /**
     * Current status of the email.
     */
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private EmailStatus status = EmailStatus.PENDING;

    /**
     * Timestamp when the email was sent.
     */
    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    /**
     * Number of retry attempts if sending failed.
     */
    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private Integer retryCount = 0;

    /**
     * Error message if email sending failed.
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Related match (if applicable).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", foreignKey = @ForeignKey(name = "fk_email_log_match"))
    private Match match;

    /**
     * Related season (if applicable).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", foreignKey = @ForeignKey(name = "fk_email_log_season"))
    private Season season;

    /**
     * Marks email as sent successfully.
     */
    public void markAsSent() {
        this.status = EmailStatus.SENT;
        this.sentAt = LocalDateTime.now();
    }

    /**
     * Marks email as failed with error message.
     * 
     * @param errorMsg Error message describing the failure
     */
    public void markAsFailed(String errorMsg) {
        this.status = EmailStatus.FAILED;
        this.errorMessage = errorMsg;
        this.retryCount++;
    }

    /**
     * Marks email for retry.
     */
    public void markForRetry() {
        this.status = EmailStatus.PENDING;
        this.retryCount++;
    }
}
