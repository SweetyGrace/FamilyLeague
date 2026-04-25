package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity representing the participation of a Team in a specific Season.
 * Maps many-to-many relationship between Team and Season.
 * Tracks team's final standing/position in the season.
 */
@Entity
@Table(name = "season_teams",
       uniqueConstraints = {
           @UniqueConstraint(name = "uc_season_team", columnNames = {"season_id", "team_id"})
       },
       indexes = {
           @Index(name = "idx_season_teams_season", columnList = "season_id"),
           @Index(name = "idx_season_teams_team", columnList = "team_id"),
           @Index(name = "idx_season_teams_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonTeam extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The season this participation belongs to.
     */
    @NotNull(message = "Season is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false, foreignKey = @ForeignKey(name = "fk_season_team_season"))
    private Season season;

    /**
     * The team participating in the season.
     */
    @NotNull(message = "Team is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false, foreignKey = @ForeignKey(name = "fk_season_team_team"))
    private Team team;

    /**
     * Final position/rank of the team in the season (1 = winner, 2 = runner-up, etc.).
     * Null if season not yet completed.
     */
    @Column(name = "final_position")
    private Integer finalPosition;

    /**
     * Points earned by the team in the season (used in league table).
     */
    @Column(name = "points")
    private Integer points;

    /**
     * Total matches played by the team.
     */
    @Column(name = "matches_played")
    private Integer matchesPlayed;

    /**
     * Number of matches won.
     */
    @Column(name = "matches_won")
    private Integer matchesWon;

    /**
     * Number of matches lost.
     */
    @Column(name = "matches_lost")
    private Integer matchesLost;

    /**
     * Number of tied matches.
     */
    @Column(name = "matches_tied")
    private Integer matchesTied;

    /**
     * Net run rate (for cricket).
     */
    @Column(name = "net_run_rate")
    private Double netRunRate;
}
