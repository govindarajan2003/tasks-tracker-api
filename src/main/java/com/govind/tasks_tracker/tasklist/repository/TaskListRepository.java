package com.govind.tasks_tracker.tasklist.repository;

import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/** Spring Data repository for TaskList entities. */
@Repository
public interface TaskListRepository extends JpaRepository<TaskList, UUID> { }
