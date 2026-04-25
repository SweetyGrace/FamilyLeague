package com.example.demo.repository;

import com.example.demo.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for MatchResult entity.
 */
@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long>, JpaSpecificationExecutor<MatchResult> {

    @Query("SELECT mr FROM MatchResult mr WHERE mr.deleted = false AND mr.match.id = :matchId")
    Optional<MatchResult> findByMatchId(@Param("matchId") Long matchId);
    
    boolean existsByMatchIdAndDeletedFalse(Long matchId);
}
