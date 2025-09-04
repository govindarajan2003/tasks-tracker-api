package com.govind.tasks_tracker.tasklist.mapper;

import com.govind.tasks_tracker.task.mapper.impl.TaskMapper;
import com.govind.tasks_tracker.tasklist.domain.dto.TaskListDto;
import com.govind.tasks_tracker.task.domain.entity.Task;
import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import com.govind.tasks_tracker.task.domain.entity.TaskStatus;
import com.govind.tasks_tracker.common.mapper.Mapper;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Maps between TaskList entity and TaskListDto without triggering lazy initialization.
 * If the tasks collection is not initialized, this mapper:
 *  - returns count = 0 (adjust to null if you prefer),
 *  - returns progress = null,
 *  - returns tasks = null.
 *
 * This makes the mapper safe with spring.jpa.open-in-view=false and without
 * requiring transactional reads or EntityGraphs.
 */
@Component
public class TaskListMapper implements Mapper<TaskList, TaskListDto> {

    private final TaskMapper taskMapper;

    public TaskListMapper(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskList fromDto(TaskListDto dto) {
        return new TaskList(
                dto.id(),
                dto.title(),
                dto.description(),
                null, // created -> set by @PrePersist or service
                Optional.ofNullable(dto.tasks())
                        .map(ts -> ts.stream().map(taskMapper::fromDto).toList())
                        .orElse(null),
                null  // updated -> set by @PrePersist/@PreUpdate or service
        );
    }

    @Override
    public TaskListDto toDto(TaskList entity) {
        final List<Task> tasks = entity.getTasks();
        final boolean loaded = tasks != null && Hibernate.isInitialized(tasks);

        Integer count = safeCount(tasks, loaded);           // 0 if not loaded (or make it null if you prefer)
        Double progress = safeProgress(tasks, loaded);      // null if not loaded
        List<?> taskDtos = loaded
                ? tasks.stream().map(taskMapper::toDto).toList()
                : null;

        return new TaskListDto(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                count,
                progress,
                (List) taskDtos // record expects List<TaskDto>; cast is safe when loaded==true
        );
    }

    /** Returns number of tasks without triggering lazy load. */
    private Integer safeCount(List<Task> tasks, boolean loaded) {
        if (tasks == null) return 0;
        return loaded ? tasks.size() : 0;   // change to 'null' if you want "unknown" instead of 0
    }

    /** Progress in [0..1] as closed/total; null if collection not loaded. */
    private Double safeProgress(List<Task> tasks, boolean loaded) {
        if (!loaded || tasks == null) return null;
        if (tasks.isEmpty()) return 0.0;
        long closed = tasks.stream().filter(t -> t.getStatus() == TaskStatus.CLOSED).count();
        return (double) closed / tasks.size();
    }
}
