package com.govind.tasks_tracker.tasklist.domain.entity;

import com.govind.tasks_tracker.task.domain.entity.Task;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA entity for a Task List.
 * - Auto-manages created/updated timestamps
 * - LAZY collection; orphan removal for clean deletes
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
@Entity
@Table(name = "task_lists")
public class TaskList {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    @OneToMany(
            mappedBy = "taskList",
            cascade = { CascadeType.PERSIST, CascadeType.REMOVE },
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Task> tasks = new ArrayList<>();

    @Column(name = "updated", nullable = false)
    private LocalDateTime updated;

    /* --- JPA lifecycle hooks for timestamps --- */

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.created = now;
        this.updated = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updated = LocalDateTime.now();
    }
}
