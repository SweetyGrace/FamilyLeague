package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entity representing a Team (e.g., Mumbai Indians, CSK).
 * Teams are independent entities that can participate across multiple seasons.
 * They maintain their identity across different years/seasons of a league.
 */
@Entity
@Table(name = "teams",
       indexes = {
           @Index(name = "idx_team_code", columnList = "code"),
           @Index(name = "idx_team_name", columnList = "name"),
           @Index(name = "idx_team_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique short code for the team (e.g., "MI", "CSK", "RCB").
     */
    @NotBlank(message = "Team code is required")
    @Size(min = 2, max = 10, message = "Team code must be between 2 and 10 characters")
    @Column(name = "code", unique = true, nullable = false, length = 10)
    private String code;

    /**
     * Full name of the team (e.g., "Mumbai Indians").
     */
    @NotBlank(message = "Team name is required")
    @Size(max = 200, message = "Team name must not exceed 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Short name or nickname of the team.
     */
    @Size(max = 50, message = "Short name must not exceed 50 characters")
    @Column(name = "short_name", length = 50)
    private String shortName;

    /**
     * City/location where the team is based.
     */
    @Size(max = 100, message = "City must not exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    /**
     * Home ground/stadium of the team.
     */
    @Size(max = 200, message = "Home ground must not exceed 200 characters")
    @Column(name = "home_ground", length = 200)
    private String homeGround;

    /**
     * Year the team was founded.
     */
    @Column(name = "founded_year")
    private Integer foundedYear;

    /**
     * Team's primary color (hex code).
     */
    @Size(max = 7, message = "Color code must not exceed 7 characters")
    @Column(name = "color_primary", length = 7)
    private String colorPrimary;

    /**
     * Team's secondary color (hex code).
     */
    @Size(max = 7, message = "Color code must not exceed 7 characters")
    @Column(name = "color_secondary", length = 7)
    private String colorSecondary;

    /**
     * URL to team logo/image.
     */
    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    /**
     * Coach name.
     */
    @Size(max = 100, message = "Coach name must not exceed 100 characters")
    @Column(name = "coach", length = 100)
    private String coach;

    /**
     * Captain name.
     */
    @Size(max = 100, message = "Captain name must not exceed 100 characters")
    @Column(name = "captain", length = 100)
    private String captain;

    /**
     * Additional information about the team.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Indicates if this team is currently active.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean active = true;
}
