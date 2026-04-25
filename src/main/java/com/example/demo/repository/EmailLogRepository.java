package com.example.demo.repository;

import com.example.demo.entity.EmailLog;
import com.example.demo.enums.EmailStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for EmailLog entity.
 */
@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long>, JpaSpecificationExecutor<EmailLog> {

    @Query("SELECT el FROM EmailLog el WHERE el.deleted = false AND el.status = :status ORDER BY el.createdAt ASC")
    List<EmailLog> findByStatusOrderByCreatedAtAsc(@Param("status") EmailStatus status);
    
    @Query("SELECT el FROM EmailLog el WHERE el.deleted = false AND el.user.id = :userId")
    Page<EmailLog> findByUserId(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT el FROM EmailLog el WHERE el.deleted = false AND el.status = :status AND el.retryCount < :maxRetries")
    List<EmailLog> findFailedEmailsForRetry(@Param("status") EmailStatus status, @Param("maxRetries") int maxRetries);
}
