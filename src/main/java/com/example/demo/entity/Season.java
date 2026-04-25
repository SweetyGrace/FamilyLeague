package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import com.example.demo.enums.SeasonStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity representing a Season (e.g., IPL 2026).
 * A Season is a specific instance of a League that takes place in a particular year.
 * Each season has matches, predictions, and its own leaderboard.
 */
@Entity
@Table(name = "seasons",
       uniqueConstraints = {
           @UniqueConstraint(name = "uc_league_year", columnNames = {"league_id", "year"})
       },
       indexes = {
           @Index(name = "idx_season_league", columnList = "league_id"),
           @Index(name = "idx_season_status", columnList = "status"),
           @Index(name = "idx_season_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Season extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The League this season belongs to.
     */
    @NotNull(message = "League is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false, foreignKey = @ForeignKey(name = "fk_season_league"))
    private League league;

    /**
     * Year of the season (e.g., 2026).
     */
    @NotNull(message = "Year is required")
    @Column(name = "year", nullable = false)
    private Integer year;

    /**
     * Display name for the season (e.g., "IPL 2026").
     */
    @NotBlank(message = "Season name is required")
    @Size(max = 200, message = "Season name must not exceed 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Description of the season.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Start date and time of the season.
     */
    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    /**
     * End date and time of the season.
     */
    @Column(name = "end_date")
    private LocalDateTime endDate;

    /**
     * Timestamp when league predictions lock (4 hours before first match).
     */
    @Column(name = "league_prediction_lock_time")
    private LocalDateTime leaguePredictionLockTime;

    /**
     * Number of teams participating in this season.
     */
    @Column(name = "team_count")
    private Integer teamCount;

    /**
     * Total number of matches in this season.
     */
    @Column(name = "match_count")
    private Integer matchCount;

    /**
     * Current status of the season (DRAFT, UPCOMING, ONGOING, COMPLETED, CLOSED).
     */
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SeasonStatus status = SeasonStatus.DRAFT;

    /**
     * Indicates if league-level predictions are locked.
     */
    @Column(name = "league_predictions_locked", nullable = false)
    @Builder.Default
    private Boolean leaguePredictionsLocked = false;

    /**
     * Checks if the season is closed (read-only mode).
     * 
     * @return true if season is closed
     */
    public boolean isClosed() {
        return SeasonStatus.CLOSED.equals(this.status);
    }

    /**
     * Marks league predictions as locked.
     */
    public void lockLeaguePredictions() {
        this.leaguePredictionsLocked = true;
    }
}
