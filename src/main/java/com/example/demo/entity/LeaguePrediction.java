package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity representing a User's league-level prediction for a season.
 * Users predict the full final standings (position 1 to n) for all teams.
 * Created before the season starts and locked 4 hours before the first match.
 */
@Entity
@Table(name = "league_predictions",
       uniqueConstraints = {
           @UniqueConstraint(name = "uc_user_season_team_position", 
                           columnNames = {"season_id", "user_id", "position"}),
           @UniqueConstraint(name = "uc_user_season_team_predicted", 
                           columnNames = {"season_id", "user_id", "predicted_team_id"})
       },
       indexes = {
           @Index(name = "idx_league_pred_season", columnList = "season_id"),
           @Index(name = "idx_league_pred_user", columnList = "user_id"),
           @Index(name = "idx_league_pred_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaguePrediction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Season for which the prediction is made.
     */
    @NotNull(message = "Season is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false, foreignKey = @ForeignKey(name = "fk_league_pred_season"))
    private Season season;

    /**
     * User making the prediction.
     */
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_league_pred_user"))
    private User user;

    /**
     * Team predicted to finish at this position.
     */
    @NotNull(message = "Predicted team is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_team_id", nullable = false, foreignKey = @ForeignKey(name = "fk_league_pred_team"))
    private Team predictedTeam;

    /**
     * Position predicted for the team (1 = winner, 2 = runner-up, etc.).
     */
    @NotNull(message = "Position is required")
    @Column(name = "position", nullable = false)
    private Integer position;

    /**
     * Actual position the team finished at (filled after season completes).
     */
    @Column(name = "actual_position")
    private Integer actualPosition;

    /**
     * Points earned for this prediction (1 if correct, 0 if incorrect).
     */
    @Column(name = "points_earned", nullable = false)
    @Builder.Default
    private Integer pointsEarned = 0;

    /**
     * Indicates if this prediction was correct.
     */
    @Column(name = "is_correct")
    private Boolean correct;

    /**
     * Evaluates the prediction against the actual result.
     * Awards 1 point if the predicted position matches the actual position.
     * 
     * @param actualPos The actual final position of the predicted team
     */
    public void evaluate(Integer actualPos) {
        this.actualPosition = actualPos;
        this.correct = this.position.equals(actualPos);
        this.pointsEarned = this.correct ? 1 : 0;
    }
}
