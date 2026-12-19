package mate.academy.taskmanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import mate.academy.taskmanagement.dto.ProjectRequestDto;
import mate.academy.taskmanagement.dto.ProjectResponseDto;
import mate.academy.taskmanagement.exception.CustomGlobalExceptionHandler;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {
    private static final String EMAIL = "owner@example.com";
    private static final String VALID_BODY = "{\"name\":\"Test project\",\"description\":\"d\","
            + "\"startDate\":\"2026-12-17\",\"endDate\":\"2027-01-31\","
            + "\"status\":\"INITIATED\"}";

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private ProjectController projectController;

    private MockMvc mockMvc;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken(EMAIL, null);
        mockMvc = MockMvcBuilders.standaloneSetup(projectController)
                .setControllerAdvice(new CustomGlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void create_validBody_returnsCreated() throws Exception {
        when(projectService.create(eq(EMAIL), any(ProjectRequestDto.class)))
                .thenReturn(response());

        mockMvc.perform(post("/api/projects")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test project"));
    }

    @Test
    void create_blankName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"status\":\"INITIATED\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }

    @Test
    void getAll_returnsProjects() throws Exception {
        when(projectService.getAll(eq(EMAIL), any(Pageable.class)))
                .thenReturn(List.of(response()));

        mockMvc.perform(get("/api/projects").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getById_missingProject_returnsNotFound() throws Exception {
        when(projectService.getById(EMAIL, 99L))
                .thenThrow(new EntityNotFoundException("Can't find project by id 99"));

        mockMvc.perform(get("/api/projects/99").principal(authentication))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Can't find project by id 99"));
    }

    @Test
    void update_validBody_returnsOk() throws Exception {
        when(projectService.update(eq(EMAIL), eq(1L), any(ProjectRequestDto.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/projects/1")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test project"));
    }

    @Test
    void delete_existingProject_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/projects/1").principal(authentication))
                .andExpect(status().isNoContent());

        verify(projectService).delete(EMAIL, 1L);
    }

    private ProjectResponseDto response() {
        ProjectResponseDto response = new ProjectResponseDto();
        response.setId(1L);
        response.setName("Test project");
        return response;
    }
}
