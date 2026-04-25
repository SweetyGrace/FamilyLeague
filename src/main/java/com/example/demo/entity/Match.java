package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import com.example.demo.enums.MatchStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity representing a Match between two teams in a season.
 * Each match has predictions and results associated with it.
 */
@Entity
@Table(name = "matches",
       indexes = {
           @Index(name = "idx_match_season", columnList = "season_id"),
           @Index(name = "idx_match_team1", columnList = "team1_id"),
           @Index(name = "idx_match_team2", columnList = "team2_id"),
           @Index(name = "idx_match_status", columnList = "status"),
           @Index(name = "idx_match_start_time", columnList = "start_time"),
           @Index(name = "idx_match_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Season this match belongs to.
     */
    @NotNull(message = "Season is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false, foreignKey = @ForeignKey(name = "fk_match_season"))
    private Season season;

    /**
     * Match number within the season (e.g., Match 1, Match 2, etc.).
     */
    @NotNull(message = "Match number is required")
    @Column(name = "match_number", nullable = false)
    private Integer matchNumber;

    /**
     * Name/title of the match (e.g., "Match 1 - MI vs CSK").
     */
    @NotBlank(message = "Match name is required")
    @Size(max = 200, message = "Match name must not exceed 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * First team (home team).
     */
    @NotNull(message = "Team 1 is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team1_id", nullable = false, foreignKey = @ForeignKey(name = "fk_match_team1"))
    private Team team1;

    /**
     * Second team (away team).
     */
    @NotNull(message = "Team 2 is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team2_id", nullable = false, foreignKey = @ForeignKey(name = "fk_match_team2"))
    private Team team2;

    /**
     * Scheduled start date and time of the match.
     */
    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * Venue/stadium where the match is played.
     */
    @Size(max = 200, message = "Venue must not exceed 200 characters")
    @Column(name = "venue", length = 200)
    private String venue;

    /**
     * Timestamp when predictions for this match lock (1 hour before start).
     */
    @Column(name = "prediction_lock_time")
    private LocalDateTime predictionLockTime;

    /**
     * Current status of the match (SCHEDULED, ONGOING, COMPLETED, CANCELLED).
     */
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private MatchStatus status = MatchStatus.SCHEDULED;

    /**
     * Match type/round (e.g., "League", "Qualifier 1", "Final").
     */
    @Size(max = 50, message = "Match type must not exceed 50 characters")
    @Column(name = "match_type", length = 50)
    private String matchType;

    /**
     * Additional information about the match.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Indicates if predictions for this match are locked.
     */
    @Column(name = "predictions_locked", nullable = false)
    @Builder.Default
    private Boolean predictionsLocked = false;

    /**
     * Indicates if result has been published for this match.
     */
    @Column(name = "result_published", nullable = false)
    @Builder.Default
    private Boolean resultPublished = false;

    /**
     * Checks if predictions should be locked based on current time.
     * 
     * @return true if current time is past the lock time
     */
    public boolean shouldBeLocked() {
        return predictionLockTime != null && LocalDateTime.now().isAfter(predictionLockTime);
    }

    /**
     * Locks predictions for this match.
     */
    public void lockPredictions() {
        this.predictionsLocked = true;
    }
}
