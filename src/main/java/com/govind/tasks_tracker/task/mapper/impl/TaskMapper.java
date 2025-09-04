package com.govind.tasks_tracker.task.mapper.impl;

import com.govind.tasks_tracker.task.domain.dto.TaskDto;
import com.govind.tasks_tracker.task.domain.entity.Task;
import com.govind.tasks_tracker.common.mapper.Mapper;
import org.springframework.stereotype.Component;

/**
 * Maps between Task entity and TaskDto.
 * Keep mappings focused; set timestamps/owner in the service layer.
 */
@Component
public class TaskMapper implements Mapper<Task, TaskDto> {

    @Override
    public Task fromDto(TaskDto taskDto) {
        // created/updated/taskList are assigned in the service on create/update
        return new Task(
                taskDto.id(),
                taskDto.title(),
                taskDto.description(),
                taskDto.dueDate(),
                taskDto.taskStatus(),
                taskDto.taskPriority(),
                null,
                null,
                null
        );
    }

    @Override
    public TaskDto toDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getPriority(),
                task.getStatus()
        );
    }
}
