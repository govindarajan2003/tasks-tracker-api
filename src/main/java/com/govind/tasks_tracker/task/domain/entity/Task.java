package com.govind.tasks_tracker.task.domain.entity;

import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity for a Task.
 * - Stores enums as STRING (stable across DBs)
 * - Auto-manages created/updated timestamps
 */
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tasks")
public class Task {

    /** Surrogate key generated as UUID by the provider. */
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description")
    private String description;

    /** Optional planned completion date. */
    @Column(name = "dueDate")
    private LocalDateTime dueDate;

    /** Workflow state stored as text for cross-DB stability. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TaskStatus status;

    /** Priority stored as text for cross-DB stability. */
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private TaskPriority priority;

    /** Creation timestamp. */
    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    /** Update timestamp. */
    @Column(name = "updated", nullable = false)
    private LocalDateTime updated;

    /** Owning list; LAZY to avoid N+1s in reads. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_list_id")
    private TaskList taskList;

    /* --- JPA lifecycle hooks for timestamps --- */

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.created = now;
        this.updated = now;
        // sensible defaults in case callers forget
        if (this.status == null) this.status = TaskStatus.OPEN;
        if (this.priority == null) this.priority = TaskPriority.MEDIUM;
    }

    @PreUpdate
    void preUpdate() {
        this.updated = LocalDateTime.now();
    }
}
