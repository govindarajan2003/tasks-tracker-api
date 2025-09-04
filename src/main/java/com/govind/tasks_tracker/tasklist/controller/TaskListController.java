package com.govind.tasks_tracker.tasklist.controller;

import com.govind.tasks_tracker.tasklist.domain.dto.TaskListDto;
import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import com.govind.tasks_tracker.tasklist.mapper.TaskListMapper;
import com.govind.tasks_tracker.tasklist.service.TaskListService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints for Task Lists.
 *
 * <p>Note: This controller uses DTOs for I/O and maps via {@link TaskListMapper}.
 * For production, add Bean Validation annotations to the DTO and use @Valid here.</p>
 */
@RestController
@RequestMapping(path = "/task-lists")
public class TaskListController {
    private final TaskListService taskListService;
    private final TaskListMapper taskListMapper;

    public TaskListController(TaskListService taskListService, TaskListMapper taskListMapper) {
        this.taskListService = taskListService;
        this.taskListMapper = taskListMapper;
    }

    /** List all task lists. */
    @GetMapping
    public ResponseEntity<List<TaskListDto>> listTaskLists() {
        var dtos = taskListService.listTaskList()
                .stream()
                .map(taskListMapper::toDto)
                .toList();
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    /** Get a single task list by id. */
    @GetMapping(path = "/{task_list_id}")
    public ResponseEntity<TaskListDto> getTaskList(@PathVariable("task_list_id") UUID taskListId) {
        return ResponseEntity.of(
                taskListService.listOneTaskListById(taskListId).map(taskListMapper::toDto)
        );
    }

    /** Create a new task list. */
    @PostMapping
    public ResponseEntity<TaskListDto> createTaskList(@RequestBody TaskListDto taskListDto) {
        TaskList saved = taskListService.createTaskList(taskListMapper.fromDto(taskListDto));
        return new ResponseEntity<>(taskListMapper.toDto(saved), HttpStatus.CREATED);
    }

    /** Update an existing task list. */
    @PutMapping(path = "/{task_list_id}")
    public ResponseEntity<TaskListDto> updateTaskList(
            @PathVariable("task_list_id") UUID taskListId,
            @RequestBody TaskListDto taskListDto
    ) {
        TaskList updated = taskListService.updateTaskById(taskListId, taskListMapper.fromDto(taskListDto));
        return new ResponseEntity<>(taskListMapper.toDto(updated), HttpStatus.OK);
    }

    /** Delete a task list (and, via cascade/orphan removal, its tasks). */
    @DeleteMapping(path = "/{task_list_id}")
    public ResponseEntity<Void> deleteTaskList(@PathVariable("task_list_id") UUID taskListId) {
        taskListService.deleteTaskList(taskListId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
