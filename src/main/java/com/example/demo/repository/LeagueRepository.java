package com.example.demo.repository;

import com.example.demo.entity.League;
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
 * Repository interface for League entity.
 */
@Repository
public interface LeagueRepository extends JpaRepository<League, Long>, JpaSpecificationExecutor<League> {

    Optional<League> findByIdAndDeletedFalse(Long id);
    
    Optional<League> findByCodeAndDeletedFalse(String code);
    
    boolean existsByCodeAndDeletedFalse(String code);
    
    @Query("SELECT l FROM League l WHERE l.deleted = false AND l.active = true")
    List<League> findAllActiveLeagues();
    
    @Query("SELECT l FROM League l WHERE l.deleted = false AND " +
           "(LOWER(l.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(l.code) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<League> searchLeagues(@Param("searchTerm") String searchTerm, Pageable pageable);
}
