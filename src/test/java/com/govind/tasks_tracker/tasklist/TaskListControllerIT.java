package com.govind.tasks_tracker.tasklist;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.govind.tasks_tracker.tasklist.domain.dto.TaskListDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** End-to-end tests for /task-lists endpoints using H2. */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class TaskListControllerIT {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Test
    void create_get_update_list_delete_flow() throws Exception {
        // CREATE
        var create = new TaskListDto(null, "Inbox", "Default list", null, null, null);
        var createdRes = mvc.perform(post("/task-lists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Inbox"))
                .andReturn();

        var created = om.readValue(createdRes.getResponse().getContentAsByteArray(), TaskListDto.class);
        assertThat(created.id()).isNotNull();

        // GET
        mvc.perform(get("/task-lists/{id}", created.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inbox"))
                .andExpect(jsonPath("$.count").value(0));

        // UPDATE
        var update = new TaskListDto(created.id(), "Renamed", "Notes", null, null, null);
        mvc.perform(put("/task-lists/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Renamed"))
                .andExpect(jsonPath("$.description").value("Notes"));

        // LIST
        mvc.perform(get("/task-lists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());

        // DELETE
        mvc.perform(delete("/task-lists/{id}", created.id()))
                .andExpect(status().isNoContent());

        // GET after delete → 404 (Controller uses ResponseEntity.of(...))
        mvc.perform(get("/task-lists/{id}", created.id()))
                .andExpect(status().isNotFound());
    }

    @Test
    void get_nonexistent_returns404() throws Exception {
        mvc.perform(get("/task-lists/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}