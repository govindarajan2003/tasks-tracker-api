package com.govind.tasks_tracker.task.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.govind.tasks_tracker.task.domain.entity.Task;
import com.govind.tasks_tracker.task.domain.entity.TaskPriority;
import com.govind.tasks_tracker.task.domain.entity.TaskStatus;
import com.govind.tasks_tracker.tasklist.domain.dto.TaskListDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** End-to-end tests for /task-lists/{id}/tasks using H2. */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class TaskControllerIT {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    UUID taskListId;

    @BeforeEach
    void createList() throws Exception {
        var res = mvc.perform(post("/task-lists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new TaskListDto(null, "Work", null, null, null, null))))
                .andExpect(status().isCreated())
                .andReturn();
        var dto = om.readValue(res.getResponse().getContentAsByteArray(), TaskListDto.class);
        taskListId = dto.id();
    }

    @Test
    void crud_flow_task_under_list() throws Exception {
        // CREATE (controller expects an entity for write)
        var create = new Task(null, "Spec draft", "v1",
                LocalDateTime.now().plusDays(2),
                TaskStatus.OPEN, TaskPriority.MEDIUM,
                null, null, null);

        var createdRes = mvc.perform(post("/task-lists/{lid}/tasks", taskListId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Spec draft"))
                .andReturn();

        var taskId = UUID.fromString(om.readTree(createdRes.getResponse().getContentAsByteArray()).get("id").asText());

        // LIST
        mvc.perform(get("/task-lists/{lid}/tasks", taskListId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(taskId.toString()));

        // GET
        mvc.perform(get("/task-lists/{lid}/tasks/{tid}", taskListId, taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId.toString()));

        // UPDATE
        var update = new Task(taskId, "Spec final", "v2",
                LocalDateTime.now().plusDays(3),
                TaskStatus.CLOSED, TaskPriority.HIGH,
                null, null, null);

        mvc.perform(put("/task-lists/{lid}/tasks/{tid}", taskListId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spec final"))
                .andExpect(jsonPath("$.taskStatus").value("CLOSED"))
                .andExpect(jsonPath("$.taskPriority").value("HIGH"));

        // DELETE
        mvc.perform(delete("/task-lists/{lid}/tasks/{tid}", taskListId, taskId))
                .andExpect(status().isNoContent());

        // GET after delete → your TaskController throws IllegalArgumentException → 400 via GlobalExceptionHandler
        mvc.perform(get("/task-lists/{lid}/tasks/{tid}", taskListId, taskId))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_without_title_returns400() throws Exception {
        var bad = Map.of("title", "  ");
        mvc.perform(post("/task-lists/{lid}/tasks", taskListId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }
}