package com.govind.tasks_tracker.tasklist.service.impl;

import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import com.govind.tasks_tracker.tasklist.repository.TaskListRepository;
import com.govind.tasks_tracker.tasklist.service.TaskListService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service for TaskList.
 * Validates inputs and manages timestamps; repositories stay thin.
 */
@Service
public class TaskListServiceImpl implements TaskListService {

    @Autowired
    private TaskListRepository taskListRepository;

    @Override
    public List<TaskList> listTaskList() {
        return taskListRepository.findAll();
    }

    @Transactional
    @Override
    public TaskList createTaskList(TaskList taskList) {
        if (taskList.getId() != null)
            throw new IllegalArgumentException("Task List already has an id!");
        if (taskList.getTitle() == null || taskList.getTitle().isBlank())
            throw new IllegalArgumentException("Task list title must contain value!");

        return taskListRepository.save(new TaskList(
                null,
                taskList.getTitle(),
                taskList.getDescription(),
                LocalDateTime.now(),
                taskList.getTasks(),
                LocalDateTime.now()
        ));
    }

    @Override
    public Optional<TaskList> listOneTaskListById(UUID taskListId) {
        return taskListRepository.findById(taskListId);
    }

    @Transactional
    @Override
    public TaskList updateTaskById(UUID taskListId, TaskList taskList) {
        if (taskList.getId() == null)
            throw new IllegalArgumentException("The tasklist must have an id!");
        if (!Objects.equals(taskListId, taskList.getId()))
            throw new IllegalArgumentException("It is not permitted to change the Id.");

        TaskList existing = listOneTaskListById(taskListId)
                .orElseThrow(() -> new IllegalArgumentException("Task list not found"));

        existing.setTitle(taskList.getTitle());
        existing.setDescription(taskList.getDescription());
        existing.setUpdated(LocalDateTime.now());
        return taskListRepository.save(existing);
    }

    @Transactional
    @Override
    public void deleteTaskList(UUID taskListId) {
        if (taskListId == null)
            throw new IllegalArgumentException("An id must be provided for taskList");
        taskListRepository.deleteById(taskListId);
    }
}
