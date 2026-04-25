package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity.
 * Provides database operations with pagination, sorting, and search capabilities.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    /**
     * Finds a user by username, excluding soft-deleted records.
     * 
     * @param username Username to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsernameAndDeletedFalse(String username);

    /**
     * Finds a user by email, excluding soft-deleted records.
     * 
     * @param email Email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmailAndDeletedFalse(String email);

    /**
     * Finds a user by ID, excluding soft-deleted records.
     * 
     * @param id User ID
     * @return Optional containing the user if found
     */
    Optional<User> findByIdAndDeletedFalse(Long id);

    /**
     * Checks if a username exists (excluding soft-deleted records).
     * 
     * @param username Username to check
     * @return true if username exists
     */
    boolean existsByUsernameAndDeletedFalse(String username);

    /**
     * Checks if an email exists (excluding soft-deleted records).
     * 
     * @param email Email to check
     * @return true if email exists
     */
    boolean existsByEmailAndDeletedFalse(String email);

    /**
     * Searches users by username or email containing the search term.
     * 
     * @param searchTerm Search term (partial match)
     * @param pageable Pagination information
     * @return Page of matching users
     */
    @Query("SELECT u FROM User u WHERE u.deleted = false AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.avatarName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Finds all active users with email notifications enabled.
     * 
     * @return List of users who can receive email notifications
     */
    @Query("SELECT u FROM User u WHERE u.deleted = false AND u.active = true AND u.emailNotificationsEnabled = true")
    java.util.List<User> findAllActiveUsersWithEmailEnabled();
}
