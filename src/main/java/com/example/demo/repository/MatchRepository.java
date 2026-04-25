package com.example.demo.repository;

import com.example.demo.entity.Match;
import com.example.demo.enums.MatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Match entity.
 */
@Repository
public interface MatchRepository extends JpaRepository<Match, Long>, JpaSpecificationExecutor<Match> {

    Optional<Match> findByIdAndDeletedFalse(Long id);
    
    @Query("SELECT m FROM Match m WHERE m.deleted = false AND m.season.id = :seasonId ORDER BY m.matchNumber")
    List<Match> findBySeasonId(@Param("seasonId") Long seasonId);
    
    @Query("SELECT m FROM Match m WHERE m.deleted = false AND m.season.id = :seasonId AND m.status = :status")
    List<Match> findBySeasonIdAndStatus(@Param("seasonId") Long seasonId, @Param("status") MatchStatus status);
    
    @Query("SELECT m FROM Match m WHERE m.deleted = false AND m.predictionsLocked = false AND m.predictionLockTime <= :now")
    List<Match> findMatchesToLock(@Param("now") LocalDateTime now);
    
    @Query("SELECT m FROM Match m WHERE m.deleted = false AND m.predictionsLocked = false AND " +
           "m.predictionLockTime BETWEEN :start AND :end")
    List<Match> findMatchesNearingLock(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
