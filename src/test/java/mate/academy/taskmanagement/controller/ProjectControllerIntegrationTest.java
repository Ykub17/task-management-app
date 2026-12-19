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
class ProjectControllerIntegrationTest extends AbstractIntegrationTest {
    private static final String OWNER = "owner@test.com";
    private static final String BODY = "{\"name\":\"New project\",\"description\":\"d\","
            + "\"startDate\":\"2026-12-17\",\"endDate\":\"2027-02-01\","
            + "\"status\":\"INITIATED\"}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = OWNER)
    void getAll_returnsOnlyOwnProjects() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(9001))
                .andExpect(jsonPath("$[0].name").value("Test project"));
    }

    @Test
    @WithMockUser(username = OWNER)
    void getById_ownProject_returnsProject() throws Exception {
        mockMvc.perform(get("/api/projects/9001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test project"))
                .andExpect(jsonPath("$.ownerId").value(9001));
    }

    @Test
    @WithMockUser(username = OWNER)
    void getById_foreignProject_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/projects/9002"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = OWNER)
    void create_validRequest_returnsCreated() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New project"))
                .andExpect(jsonPath("$.ownerId").value(9001));
    }

    @Test
    @WithMockUser(username = OWNER)
    void create_invalidRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = OWNER)
    void update_ownProject_returnsUpdated() throws Exception {
        mockMvc.perform(put("/api/projects/9001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New project"));
    }

    @Test
    @WithMockUser(username = OWNER)
    void delete_ownProject_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/projects/9001"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = OWNER)
    void delete_foreignProject_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/projects/9002"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAll_withoutAuthentication_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isForbidden());
    }
}
