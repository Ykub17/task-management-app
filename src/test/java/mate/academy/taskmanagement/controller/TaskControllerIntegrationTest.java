package mate.academy.taskmanagement.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import mate.academy.taskmanagement.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(
        scripts = {"/sql/cleanup.sql", "/sql/insert-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
@Sql(
        scripts = "/sql/cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
)
class TaskControllerIntegrationTest extends AbstractIntegrationTest {
    private static final String OWNER = "owner@test.com";
    private static final String BODY = "{\"name\":\"New task\",\"description\":\"d\","
            + "\"priority\":\"HIGH\",\"status\":\"IN_PROGRESS\","
            + "\"dueDate\":\"2027-01-20\",\"projectId\":9001,\"assigneeId\":9001,"
            + "\"labelIds\":[9001]}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = OWNER)
    void getAllByProject_returnsTasks() throws Exception {
        mockMvc.perform(get("/api/tasks").param("projectId", "9001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Test task"));
    }

    @Test
    @WithMockUser(username = OWNER)
    void getById_ownTask_returnsTask() throws Exception {
        mockMvc.perform(get("/api/tasks/9001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test task"));
    }

    @Test
    @WithMockUser(username = OWNER)
    void getById_foreignTask_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/9002"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = OWNER)
    void create_validRequest_returnsCreated() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New task"));
    }

    @Test
    @WithMockUser(username = OWNER)
    void create_invalidRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = OWNER)
    void update_ownTask_returnsUpdated() throws Exception {
        mockMvc.perform(put("/api/tasks/9001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New task"));
    }

    @Test
    @WithMockUser(username = OWNER)
    void delete_ownTask_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/tasks/9001"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = OWNER)
    void delete_foreignTask_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/tasks/9002"))
                .andExpect(status().isNotFound());
    }
}
