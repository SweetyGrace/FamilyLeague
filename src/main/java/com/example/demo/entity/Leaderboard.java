package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity representing a User's position and points on the leaderboard for a season.
 * Calculated asynchronously after match results are published.
 * Tracks both match-level and league-level prediction points.
 */
@Entity
@Table(name = "leaderboards",
       uniqueConstraints = {
           @UniqueConstraint(name = "uc_season_user_leaderboard", 
                           columnNames = {"season_id", "user_id"})
       },
       indexes = {
           @Index(name = "idx_leaderboard_season", columnList = "season_id"),
           @Index(name = "idx_leaderboard_user", columnList = "user_id"),
           @Index(name = "idx_leaderboard_rank", columnList = "rank"),
           @Index(name = "idx_leaderboard_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Leaderboard extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Season for which this leaderboard entry applies.
     */
    @NotNull(message = "Season is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false, foreignKey = @ForeignKey(name = "fk_leaderboard_season"))
    private Season season;

    /**
     * User whose leaderboard entry this is.
     */
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_leaderboard_user"))
    private User user;

    /**
     * Total points earned from match-level predictions.
     */
    @Column(name = "match_prediction_points", nullable = false)
    @Builder.Default
    private Integer matchPredictionPoints = 0;

    /**
     * Total points earned from league-level predictions.
     */
    @Column(name = "league_prediction_points", nullable = false)
    @Builder.Default
    private Integer leaguePredictionPoints = 0;

    /**
     * Total points (sum of match and league prediction points).
     */
    @Column(name = "total_points", nullable = false)
    @Builder.Default
    private Integer totalPoints = 0;

    /**
     * Current rank/position on the leaderboard (1 = first place).
     */
    @Column(name = "rank")
    private Integer rank;

    /**
     * Previous rank (for tracking movement).
     */
    @Column(name = "previous_rank")
    private Integer previousRank;

    /**
     * Number of correct match winner predictions.
     */
    @Column(name = "correct_match_predictions", nullable = false)
    @Builder.Default
    private Integer correctMatchPredictions = 0;

    /**
     * Number of correct toss winner predictions.
     */
    @Column(name = "correct_toss_predictions", nullable = false)
    @Builder.Default
    private Integer correctTossPredictions = 0;

    /**
     * Number of correct player of the match predictions.
     */
    @Column(name = "correct_potm_predictions", nullable = false)
    @Builder.Default
    private Integer correctPotmPredictions = 0;

    /**
     * Total number of matches predicted.
     */
    @Column(name = "total_matches_predicted", nullable = false)
    @Builder.Default
    private Integer totalMatchesPredicted = 0;

    /**
     * Updates the total points by summing match and league prediction points.
     */
    public void calculateTotalPoints() {
        this.totalPoints = this.matchPredictionPoints + this.leaguePredictionPoints;
    }

    /**
     * Updates the rank, storing the previous rank first.
     * 
     * @param newRank The new rank to assign
     */
    public void updateRank(Integer newRank) {
        this.previousRank = this.rank;
        this.rank = newRank;
    }
}
