package com.govind.tasks_tracker.tasklist.service;

import com.govind.tasks_tracker.task.domain.entity.Task;
import com.govind.tasks_tracker.task.domain.entity.TaskPriority;
import com.govind.tasks_tracker.task.domain.entity.TaskStatus;
import com.govind.tasks_tracker.task.repository.TaskRepository;
import com.govind.tasks_tracker.task.service.TaskService;
import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import com.govind.tasks_tracker.tasklist.repository.TaskListRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service for Task.
 * Owns defaults (OPEN/MEDIUM) and timestamp management.
 */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskListRepository taskListRepository;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository, TaskListRepository taskListRepository) {
        this.taskRepository = taskRepository;
        this.taskListRepository = taskListRepository;
    }

    @Override
    public List<Task> listTasks(UUID taskListId) {
        return taskRepository.findAllTaskByTaskListId(taskListId);
    }

    @Override
    public Task createTask(UUID taskListId, Task task) {
        if (task.getId() != null)
            throw new IllegalArgumentException("Task already has an id!");
        if (task.getTitle() == null || task.getTitle().isBlank())
            throw new IllegalArgumentException("Task has no title!");

        TaskList taskList = taskListRepository.findById(taskListId)
                .orElseThrow(() -> new IllegalArgumentException("Task List with that id does not exist!"));

        // Defaults for new tasks; adjust if you later add user-configurable defaults
        Task created = new Task(
                null,
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                TaskStatus.OPEN,
                TaskPriority.MEDIUM,
                LocalDateTime.now(),
                LocalDateTime.now(),
                taskList
        );
        taskRepository.save(created);
        return created;
    }

    @Override
    public Optional<Task> getTaskById(UUID taskListId, UUID taskId) {
        return taskRepository.findByTaskListIdAndTaskId(taskListId, taskId);
    }

    @Transactional
    @Override
    public Task updateTask(UUID taskListId, UUID taskId, Task task) {
        if (task.getId() == null)
            throw new IllegalArgumentException("Id must be specified!");
        if (!Objects.equals(taskId, task.getId()))
            throw new IllegalArgumentException("The id is mismatched!");
        if (task.getPriority() == null)
            throw new IllegalArgumentException("The priority is not specified!");
        if (task.getStatus() == null)
            throw new IllegalArgumentException("The status is not specified!");

        Task existing = taskRepository.findByTaskListIdAndTaskId(taskListId, taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task with specified id not found"));

        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setDueDate(task.getDueDate());
        existing.setPriority(task.getPriority());
        existing.setStatus(task.getStatus());
        existing.setUpdated(LocalDateTime.now());

        return taskRepository.save(existing);
    }

    @Transactional
    @Override
    public void deleteTask(UUID taskListId, UUID taskId) {
        taskRepository.deleteByTaskListIdAndTaskId(taskListId, taskId);
    }
}
