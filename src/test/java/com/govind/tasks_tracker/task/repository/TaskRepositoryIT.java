package com.govind.tasks_tracker.task.repository;

import com.govind.tasks_tracker.task.domain.entity.Task;
import com.govind.tasks_tracker.task.domain.entity.TaskPriority;
import com.govind.tasks_tracker.task.domain.entity.TaskStatus;
import com.govind.tasks_tracker.tasklist.domain.entity.TaskList;
import com.govind.tasks_tracker.tasklist.repository.TaskListRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** JPA integration tests against H2 for custom queries. */
@DataJpaTest
@ActiveProfiles("test")
class TaskRepositoryIT {

    @Autowired TaskRepository tasks;
    @Autowired TaskListRepository lists;

    @Test
    void findByTaskListIdAndTaskId_finds_record() {
        var list = new TaskList(null, "Inbox", null, LocalDateTime.now(), null, LocalDateTime.now());
        lists.save(list);

        var t = new Task(null, "A", null, null,
                TaskStatus.OPEN, TaskPriority.MEDIUM,
                LocalDateTime.now(), LocalDateTime.now(), list);
        tasks.save(t);

        var found = tasks.findByTaskListIdAndTaskId(list.getId(), t.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("A");
    }

    @Test
    void deleteByTaskListIdAndTaskId_removes_row() {
        var list = new TaskList(null, "Inbox", null, LocalDateTime.now(), null, LocalDateTime.now());
        lists.save(list);

        var t = new Task(null, "B", null, null,
                TaskStatus.OPEN, TaskPriority.LOW,
                LocalDateTime.now(), LocalDateTime.now(), list);
        tasks.save(t);

        tasks.deleteByTaskListIdAndTaskId(list.getId(), t.getId());
        assertThat(tasks.findById(t.getId())).isEmpty();
    }
}