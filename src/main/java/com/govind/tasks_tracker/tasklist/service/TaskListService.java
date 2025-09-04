package com.govind.tasks_tracker.tasklist.service;

import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Use cases for managing task lists.
 * Controllers depend on this interface; implementations handle validation/timestamps.
 */
public interface TaskListService {
    List<TaskList> listTaskList();
    TaskList createTaskList(TaskList taskList);
    Optional<TaskList> listOneTaskListById(UUID task_list_id);
    TaskList updateTaskById(UUID task_list_id, TaskList taskList);
    void deleteTaskList(UUID task_list_id);
}
