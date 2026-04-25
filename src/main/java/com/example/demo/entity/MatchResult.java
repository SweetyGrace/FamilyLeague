package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity representing the actual result of a match.
 * Populated by Admin after the match concludes.
 * Used to evaluate user predictions and calculate points.
 */
@Entity
@Table(name = "match_results",
       uniqueConstraints = {
           @UniqueConstraint(name = "uc_match_result", columnNames = {"match_id"})
       },
       indexes = {
           @Index(name = "idx_match_result_match", columnList = "match_id"),
           @Index(name = "idx_match_result_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResult extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Match for which this is the result.
     */
    @NotNull(message = "Match is required")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false, unique = true, 
                foreignKey = @ForeignKey(name = "fk_match_result_match"))
    private Match match;

    /**
     * Team that won the match. Null if match was tied or abandoned.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id", foreignKey = @ForeignKey(name = "fk_match_result_winner"))
    private Team winner;

    /**
     * Team that won the toss.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "toss_winner_id", foreignKey = @ForeignKey(name = "fk_match_result_toss"))
    private Team tossWinner;

    /**
     * Player awarded Player of the Match.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "potm_id", foreignKey = @ForeignKey(name = "fk_match_result_potm"))
    private Player playerOfTheMatch;

    /**
     * Indicates if the match was tied.
     */
    @Column(name = "is_tied", nullable = false)
    @Builder.Default
    private Boolean isTied = false;

    /**
     * Score of team 1 (e.g., "180/6").
     */
    @Column(name = "team1_score", length = 50)
    private String team1Score;

    /**
     * Score of team 2 (e.g., "175/9").
     */
    @Column(name = "team2_score", length = 50)
    private String team2Score;

    /**
     * Result summary (e.g., "MI won by 5 wickets").
     */
    @Column(name = "result_summary", length = 500)
    private String resultSummary;

    /**
     * Additional notes or remarks about the match.
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Indicates if points have been calculated for this result.
     */
    @Column(name = "points_calculated", nullable = false)
    @Builder.Default
    private Boolean pointsCalculated = false;
}
