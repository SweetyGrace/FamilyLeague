package com.example.demo.repository;

import com.example.demo.entity.Leaderboard;
import org.springframework. data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Leaderboard entity.
 */
@Repository
public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long>, JpaSpecificationExecutor<Leaderboard> {

    @Query("SELECT lb FROM Leaderboard lb WHERE lb.deleted = false AND lb.season.id = :seasonId AND lb.user.id = :userId")
    Optional<Leaderboard> findBySeasonIdAndUserId(@Param("seasonId") Long seasonId, @Param("userId") Long userId);
    
    @Query("SELECT lb FROM Leaderboard lb WHERE lb.deleted = false AND lb.season.id = :seasonId ORDER BY lb.rank ASC")
    Page<Leaderboard> findBySeasonIdOrderByRankAsc(@Param("seasonId") Long seasonId, Pageable pageable);
    
    @Query("SELECT lb FROM Leaderboard lb WHERE lb.deleted = false AND lb.season.id = :seasonId ORDER BY lb.totalPoints DESC, lb.correctMatchPredictions DESC")
    List<Leaderboard> findBySeasonIdSortedForRankCalculation(@Param("seasonId") Long seasonId);
}
