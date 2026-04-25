package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import com.example.demo.enums.PlayerRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

/**
 * Entity representing a Player in the league.
 * Players belong to teams and can be selected as Player of the Match in predictions.
 */
@Entity
@Table(name = "players",
       indexes = {
           @Index(name = "idx_player_team", columnList = "team_id"),
           @Index(name = "idx_player_name", columnList = "name"),
           @Index(name = "idx_player_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Player extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Player's full name.
     */
    @NotBlank(message = "Player name is required")
    @Size(max = 200, message = "Player name must not exceed 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Team the player belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", foreignKey = @ForeignKey(name = "fk_player_team"))
    private Team team;

    /**
     * Player's role (BATSMAN, BOWLER, ALL_ROUNDER, WICKET_KEEPER).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20)
    private PlayerRole role;

    /**
     * Player's jersey number.
     */
    @Column(name = "jersey_number")
    private Integer jerseyNumber;

    /**
     * Batting style (e.g., "Right-hand bat").
     */
    @Size(max = 50, message = "Batting style must not exceed 50 characters")
    @Column(name = "batting_style", length = 50)
    private String battingStyle;

    /**
     * Bowling style (e.g., "Right-arm fast").
     */
    @Size(max = 50, message = "Bowling style must not exceed 50 characters")
    @Column(name = "bowling_style", length = 50)
    private String bowlingStyle;

    /**
     * Player's nationality.
     */
    @Size(max = 100, message = "Nationality must not exceed 100 characters")
    @Column(name = "nationality", length = 100)
    private String nationality;

    /**
     * Player's date of birth.
     */
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    /**
     * URL to player's photo.
     */
    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    /**
     * Additional information about the player.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Indicates if the player is currently active.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean active = true;
}
