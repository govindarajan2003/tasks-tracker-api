package com.govind.tasks_tracker.tasklist.domain.dto;

import com.govind.tasks_tracker.task.domain.dto.TaskDto;

import java.util.List;
import java.util.UUID;

/**
 * Read/write model for TaskList endpoints.
 * Add Bean Validation (e.g., @NotBlank on title) when you tighten the API.
 */
public record TaskListDto(
        UUID id,
        String title,
        String description,
        Integer count,     // derived: number of tasks
        Double progress,   // derived: fraction [0..1] closed
        List<TaskDto> tasks
) { }
