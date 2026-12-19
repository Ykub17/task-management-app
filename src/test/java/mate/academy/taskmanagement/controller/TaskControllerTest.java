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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import mate.academy.taskmanagement.dto.TaskRequestDto;
import mate.academy.taskmanagement.dto.TaskResponseDto;
import mate.academy.taskmanagement.exception.CustomGlobalExceptionHandler;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.service.TaskService;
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
class TaskControllerTest {
    private static final String EMAIL = "owner@example.com";
    private static final String VALID_BODY = "{\"name\":\"Task\",\"priority\":\"MEDIUM\","
            + "\"status\":\"NOT_STARTED\",\"dueDate\":\"2027-01-10\",\"projectId\":1,"
            + "\"assigneeId\":2,\"labelIds\":[3]}";

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private MockMvc mockMvc;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken(EMAIL, null);
        mockMvc = MockMvcBuilders.standaloneSetup(taskController)
                .setControllerAdvice(new CustomGlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void create_validBody_returnsCreated() throws Exception {
        when(taskService.create(eq(EMAIL), any(TaskRequestDto.class))).thenReturn(response());

        mockMvc.perform(post("/api/tasks")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Task"));
    }

    @Test
    void create_missingProjectId_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Task\",\"priority\":\"LOW\","
                                + "\"status\":\"NOT_STARTED\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void getAllByProject_returnsTasks() throws Exception {
        when(taskService.getAllByProject(eq(EMAIL), eq(1L), any(Pageable.class)))
                .thenReturn(List.of(response()));

        mockMvc.perform(get("/api/tasks")
                        .principal(authentication)
                        .param("projectId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getById_missingTask_returnsNotFound() throws Exception {
        when(taskService.getById(EMAIL, 99L))
                .thenThrow(new EntityNotFoundException("Can't find task by id 99"));

        mockMvc.perform(get("/api/tasks/99").principal(authentication))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_validBody_returnsOk() throws Exception {
        when(taskService.update(eq(EMAIL), eq(1L), any(TaskRequestDto.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/tasks/1")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Task"));
    }

    @Test
    void delete_existingTask_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/tasks/1").principal(authentication))
                .andExpect(status().isNoContent());

        verify(taskService).delete(EMAIL, 1L);
    }

    private TaskResponseDto response() {
        TaskResponseDto response = new TaskResponseDto();
        response.setId(1L);
        response.setName("Task");
        return response;
    }
}
