package com.govind.tasks_tracker.task.controller;

import com.govind.tasks_tracker.task.domain.dto.TaskDto;
import com.govind.tasks_tracker.task.domain.entity.Task;
import com.govind.tasks_tracker.task.mapper.impl.TaskMapper;
import com.govind.tasks_tracker.task.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints for managing Tasks that belong to a Task List.
 *
 * <p>Route prefix: <code>/task-lists/{task_list_id}/tasks</code></p>
 * <p>Note: For brevity this controller accepts an Entity on write.
 * In production, prefer a create/update DTO and map it to the entity.</p>
 */
@RestController
@RequestMapping("/task-lists/{task_list_id}/tasks")
public class TaskController {

    private final TaskMapper taskMapper;
    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    /**
     * List all tasks under a given task list.
     */
    @GetMapping
    public ResponseEntity<List<TaskDto>> listAllTasks(@PathVariable("task_list_id") UUID taskListId) {
        var dtos = taskService.listTasks(taskListId)
                .stream()
                .map(taskMapper::toDto)
                .toList();
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    /**
     * Get a single task by id within a task list.
     * Returns 400 via the global handler if not found (demo-friendly).
     */
    @GetMapping("/{task_id}")
    public ResponseEntity<TaskDto> getTask(
            @PathVariable("task_list_id") UUID taskListId,
            @PathVariable("task_id") UUID taskId
    ) {
        var dto = taskService.getTaskById(taskListId, taskId)
                .map(taskMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("No Task found with that id"));
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    /**
     * Create a new task under a task list.
     * Note: Prefer a CreateTaskDto for public APIs; entity is used here to keep the sample short.
     */
    @PostMapping
    public ResponseEntity<TaskDto> createTask(
            @PathVariable("task_list_id") UUID taskListId,
            @RequestBody Task task
    ) {
        var created = taskService.createTask(taskListId, task);
        return new ResponseEntity<>(taskMapper.toDto(created), HttpStatus.CREATED);
    }

    /**
     * Full update of a task.
     * Note: Prefer PATCH for partial updates and/or an UpdateTaskDto.
     */
    @PutMapping("/{task_id}")
    public ResponseEntity<TaskDto> updateTask(
            @PathVariable("task_list_id") UUID taskListId,
            @PathVariable("task_id") UUID taskId,
            @RequestBody Task task
    ) {
        var updated = taskService.updateTask(taskListId, taskId, task);
        return new ResponseEntity<>(taskMapper.toDto(updated), HttpStatus.OK);
    }

    /**
     * Delete a task. Returns 204 on success.
     */
    @DeleteMapping("/{task_id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("task_list_id") UUID taskListId,
            @PathVariable("task_id") UUID taskId
    ) {
        taskService.deleteTask(taskListId, taskId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
