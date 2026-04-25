package com.example.demo.repository;

import com.example.demo.entity.LeaguePrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for LeaguePrediction entity.
 */
@Repository
public interface LeaguePredictionRepository extends JpaRepository<LeaguePrediction, Long>, JpaSpecificationExecutor<LeaguePrediction> {

    @Query("SELECT lp FROM LeaguePrediction lp WHERE lp.deleted = false AND lp.season.id = :seasonId AND lp.user.id = :userId ORDER BY lp.position")
    List<LeaguePrediction> findBySeasonIdAndUserId(@Param("seasonId") Long seasonId, @Param("userId") Long userId);
    
    @Query("SELECT lp FROM LeaguePrediction lp WHERE lp.deleted = false AND lp.season.id = :seasonId ORDER BY lp.user.id, lp.position")
    List<LeaguePrediction> findBySeasonId(@Param("seasonId") Long seasonId);
    
    @Query("SELECT COUNT(DISTINCT lp.user.id) FROM LeaguePrediction lp WHERE lp.deleted = false AND lp.season.id = :seasonId")
    long countUsersWithPredictionsBySeasonId(@Param("seasonId") Long seasonId);
}
