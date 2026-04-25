package com.example.demo.repository;

import com.example.demo.entity.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Player entity.
 */
@Repository
public interface PlayerRepository extends JpaRepository<Player, Long>, JpaSpecificationExecutor<Player> {

    Optional<Player> findByIdAndDeletedFalse(Long id);
    
    @Query("SELECT p FROM Player p WHERE p.deleted = false AND p.team.id = :teamId")
    List<Player> findByTeamId(@Param("teamId") Long teamId);
    
    @Query("SELECT p FROM Player p WHERE p.deleted = false AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Player> searchPlayers(@Param("searchTerm") String searchTerm, Pageable pageable);
}
