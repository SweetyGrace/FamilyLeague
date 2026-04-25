package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity representing a User's match-level prediction.
 * Users predict: match winner, toss winner, and player of the match.
 * Created before the match and locked 1 hour before match starts.
 */
@Entity
@Table(name = "match_predictions",
       uniqueConstraints = {
           @UniqueConstraint(name = "uc_user_match_prediction", 
                           columnNames = {"match_id", "user_id"})
       },
       indexes = {
           @Index(name = "idx_match_pred_match", columnList = "match_id"),
           @Index(name = "idx_match_pred_user", columnList = "user_id"),
           @Index(name = "idx_match_pred_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchPrediction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Match for which the prediction is made.
     */
    @NotNull(message = "Match is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false, foreignKey = @ForeignKey(name = "fk_match_pred_match"))
    private Match match;

    /**
     * User making the prediction.
     */
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_match_pred_user"))
    private User user;

    /**
     * Team predicted to win the match.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_winner_id", foreignKey = @ForeignKey(name = "fk_match_pred_winner"))
    private Team predictedWinner;

    /**
     * Team predicted to win the toss.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_toss_winner_id", foreignKey = @ForeignKey(name = "fk_match_pred_toss"))
    private Team predictedTossWinner;

    /**
     * Player predicted to be Player of the Match.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_potm_id", foreignKey = @ForeignKey(name = "fk_match_pred_potm"))
    private Player predictedPlayerOfTheMatch;

    /**
     * Points earned for predicting match winner correctly.
     */
    @Column(name = "points_winner", nullable = false)
    @Builder.Default
    private Integer pointsWinner = 0;

    /**
     * Points earned for predicting toss winner correctly.
     */
    @Column(name = "points_toss", nullable = false)
    @Builder.Default
    private Integer pointsToss = 0;

    /**
     * Points earned for predicting player of the match correctly.
     */
    @Column(name = "points_potm", nullable = false)
    @Builder.Default
    private Integer pointsPotm = 0;

    /**
     * Total points earned for this match prediction.
     */
    @Column(name = "total_points", nullable = false)
    @Builder.Default
    private Integer totalPoints = 0;

    /**
     * Evaluates all components of the prediction and calculates points.
     * 
     * @param result The actual match result
     */
    public void evaluate(MatchResult result) {
        // Check winner prediction
        if (predictedWinner != null && result.getWinner() != null 
                && predictedWinner.getId().equals(result.getWinner().getId())) {
            this.pointsWinner = 1;
        }

        // Check toss winner prediction
        if (predictedTossWinner != null && result.getTossWinner() != null 
                && predictedTossWinner.getId().equals(result.getTossWinner().getId())) {
            this.pointsToss = 1;
        }

        // Check player of the match prediction
        if (predictedPlayerOfTheMatch != null && result.getPlayerOfTheMatch() != null 
                && predictedPlayerOfTheMatch.getId().equals(result.getPlayerOfTheMatch().getId())) {
            this.pointsPotm = 1;
        }

        // Handle tied matches - both teams get 1 point for winner prediction
        if (result.getIsTied() && predictedWinner != null) {
            Team team1 = result.getMatch().getTeam1();
            Team team2 = result.getMatch().getTeam2();
            if (predictedWinner.getId().equals(team1.getId()) || predictedWinner.getId().equals(team2.getId())) {
                this.pointsWinner = 1;
            }
        }

        // Calculate total
        this.totalPoints = this.pointsWinner + this.pointsToss + this.pointsPotm;
    }
}
