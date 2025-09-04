package com.govind.tasks_tracker.task.domain.dto;

import com.govind.tasks_tracker.task.domain.entity.TaskPriority;
import com.govind.tasks_tracker.task.domain.entity.TaskStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-model for tasks returned by the API.
 * If you add fields to the entity, expose only what the client needs here.
 */
public record TaskDto(
        UUID id,
        String title,
        String description,
        LocalDateTime dueDate,
        TaskPriority taskPriority,
        TaskStatus taskStatus
) { }
