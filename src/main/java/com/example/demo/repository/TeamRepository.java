package com.example.demo.repository;

import com.example.demo.entity.Team;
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
 * Repository interface for Team entity.
 */
@Repository
public interface TeamRepository extends JpaRepository<Team, Long>, JpaSpecificationExecutor<Team> {

    Optional<Team> findByIdAndDeletedFalse(Long id);
    
    Optional<Team> findByCodeAndDeletedFalse(String code);
    
    boolean existsByCodeAndDeletedFalse(String code);
    
    @Query("SELECT t FROM Team t WHERE t.deleted = false AND t.active = true")
    List<Team> findAllActiveTeams();
    
    @Query("SELECT t FROM Team t WHERE t.deleted = false AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.code) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Team> searchTeams(@Param("searchTerm") String searchTerm, Pageable pageable);
}
