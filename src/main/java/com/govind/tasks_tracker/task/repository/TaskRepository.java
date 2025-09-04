package com.govind.tasks_tracker.task.repository;

import com.govind.tasks_tracker.task.domain.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Data access for Task entities.
 * Query methods are scoped by owning TaskList for multi-tenant safety.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    @Query("SELECT t FROM Task t WHERE t.taskList.id = :taskListId")
    List<Task> findAllTaskByTaskListId(@Param("taskListId") UUID taskListId);

    @Query("SELECT t FROM Task t WHERE t.taskList.id = :taskListId AND t.id = :id")
    Optional<Task> findByTaskListIdAndTaskId(@Param("taskListId") UUID taskListId,
                                             @Param("id") UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Task t WHERE t.taskList.id = :taskListId AND t.id = :id")
    void deleteByTaskListIdAndTaskId(@Param("taskListId") UUID taskListId,
                                     @Param("id") UUID id);
}
