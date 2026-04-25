package com.example.demo.repository;

import com.example.demo.entity.MatchPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for MatchPrediction entity.
 */
@Repository
public interface MatchPredictionRepository extends JpaRepository<MatchPrediction, Long>, JpaSpecificationExecutor<MatchPrediction> {

    @Query("SELECT mp FROM MatchPrediction mp WHERE mp.deleted = false AND mp.match.id = :matchId AND mp.user.id = :userId")
    Optional<MatchPrediction> findByMatchIdAndUserId(@Param("matchId") Long matchId, @Param("userId") Long userId);
    
    @Query("SELECT mp FROM MatchPrediction mp WHERE mp.deleted = false AND mp.match.id = :matchId")
    List<MatchPrediction> findByMatchId(@Param("matchId") Long matchId);
    
    @Query("SELECT mp FROM MatchPrediction mp WHERE mp.deleted = false AND mp.match.season.id = :seasonId AND mp.user.id = :userId")
    List<MatchPrediction> findBySeasonIdAndUserId(@Param("seasonId") Long seasonId, @Param("userId") Long userId);
    
    @Query("SELECT COUNT(mp) FROM MatchPrediction mp WHERE mp.deleted = false AND mp.match.id = :matchId")
    long countByMatchId(@Param("matchId") Long matchId);
}
