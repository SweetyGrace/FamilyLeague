package com.example.demo.entity;

import com.example.demo.entity.base.BaseEntity;
import com.example.demo.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a User in the Family League Platform.
 * Users can have roles (ADMIN or USER) and participate in predictions.
 * Supports custom avatar names and profile pictures.
 */
@Entity
@Table(name = "users", 
       indexes = {
           @Index(name = "idx_user_email", columnList = "email"),
           @Index(name = "idx_user_username", columnList = "username"),
           @Index(name = "idx_user_deleted", columnList = "is_deleted")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique username for login. Required, 3-50 characters.
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    /**
     * Unique email address. Required for notifications.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    /**
     * Hashed password. Never exposed in API responses.
     */
    @NotBlank(message = "Password is required")
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Display name/avatar name for the user.
     */
    @Size(max = 100, message = "Avatar name must not exceed 100 characters")
    @Column(name = "avatar_name", length = 100)
    private String avatarName;

    /**
     * URL or path to profile picture.
     */
    @Column(name = "profile_pic_url", length = 500)
    private String profilePicUrl;

    /**
     * User's role(s) in the system. Can be ADMIN or USER.
     * Uses ElementCollection to store roles in a separate table.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", 
                     joinColumns = @JoinColumn(name = "user_id"),
                     indexes = @Index(name = "idx_user_roles_user_id", columnList = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * Indicates if the user account is active.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Indicates if the user wants to receive email notifications.
     */
    @Column(name = "email_notifications_enabled", nullable = false)
    @Builder.Default
    private Boolean emailNotificationsEnabled = true;

    /**
     * Helper method to add a role to the user.
     * 
     * @param role Role to be added
     */
    public void addRole(Role role) {
        if (this.roles == null) {
            this.roles = new HashSet<>();
        }
        this.roles.add(role);
    }

    /**
     * Helper method to check if user has a specific role.
     * 
     * @param role Role to check
     * @return true if user has the role, false otherwise
     */
    public boolean hasRole(Role role) {
        return this.roles != null && this.roles.contains(role);
    }
}
