package com.example.demo.repository;

import com.example.demo.entity.Season;
import com.example.demo.enums.SeasonStatus;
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
 * Repository interface for Season entity.
 */
@Repository
public interface SeasonRepository extends JpaRepository<Season, Long>, JpaSpecificationExecutor<Season> {

    Optional<Season> findByIdAndDeletedFalse(Long id);
    
    @Query("SELECT s FROM Season s WHERE s.deleted = false AND s.league.id = :leagueId")
    List<Season> findByLeagueId(@Param("leagueId") Long leagueId);
    
    @Query("SELECT s FROM Season s WHERE s.deleted = false AND s.status = :status")
    List<Season> findByStatus(@Param("status") SeasonStatus status);
    
    @Query("SELECT s FROM Season s WHERE s.deleted = false AND s.league.id = :leagueId AND s.year = :year")
    Optional<Season> findByLeagueIdAndYear(@Param("leagueId") Long leagueId, @Param("year") Integer year);
    
    @Query("SELECT s FROM Season s WHERE s.deleted = false AND " +
           "(LOWER(s.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Season> searchSeasons(@Param("searchTerm") String searchTerm, Pageable pageable);
}
