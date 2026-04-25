package com.example.demo.entity.base;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Base abstract class for all auditable entities.
 * Provides common audit fields: created_at, created_by, updated_at, updated_by, deleted_at, deleted_by.
 * Implements soft delete pattern where records are marked as deleted rather than physically removed.
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    /**
     * Timestamp when the entity was created. Automatically populated on persist.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Username/ID of the user who created this entity. Automatically populated on persist.
     */
    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    /**
     * Timestamp when the entity was last updated. Automatically updated on merge.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Username/ID of the user who last updated this entity. Automatically updated on merge.
     */
    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    /**
     * Timestamp when the entity was soft deleted. Null indicates the entity is not deleted.
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /**
     * Username/ID of the user who deleted this entity. Null if not deleted.
     */
    @Column(name = "deleted_by", length = 100)
    private String deletedBy;

    /**
     * Flag indicating if this entity is soft deleted.
     */
    @Column(name = "is_deleted", nullable = false)
    private Boolean deleted = false;

    /**
     * Marks this entity as deleted (soft delete).
     * Sets deleted flag to true and records deletion timestamp and user.
     * 
     * @param deletedBy Username/ID of the user performing the deletion
     */
    public void markAsDeleted(String deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
    }

    /**
     * Pre-persist callback to ensure deleted flag is initialized.
     */
    @PrePersist
    protected void onCreate() {
        if (this.deleted == null) {
            this.deleted = false;
        }
    }
}
