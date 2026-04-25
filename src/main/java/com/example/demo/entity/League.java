package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entity representing a League (e.g., IPL, World Cup).
 * A League is an umbrella concept that can have multiple Seasons.
 * Leagues are independent entities that persist across years.
 */
@Entity
@Table(name = "leagues",
       indexes = {
           @Index(name = "idx_league_code", columnList = "code"),
           @Index(name = "idx_league_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class League extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique code for the league (e.g., "IPL", "WC").
     */
    @NotBlank(message = "League code is required")
    @Size(min = 2, max = 20, message = "League code must be between 2 and 20 characters")
    @Column(name = "code", unique = true, nullable = false, length = 20)
    private String code;

    /**
     * Full name of the league (e.g., "Indian Premier League").
     */
    @NotBlank(message = "League name is required")
    @Size(max = 200, message = "League name must not exceed 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Description of the league.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Sport type (e.g., "Cricket", "Football").
     */
    @Size(max = 50, message = "Sport must not exceed 50 characters")
    @Column(name = "sport", length = 50)
    private String sport;

    /**
     * Country where the league is primarily hosted.
     */
    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Column(name = "country", length = 100)
    private String country;

    /**
     * URL to league logo/image.
     */
    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    /**
     * Indicates if this league is currently active.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean active = true;
}
