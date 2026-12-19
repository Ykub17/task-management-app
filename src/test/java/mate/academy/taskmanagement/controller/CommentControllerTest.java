package mate.academy.taskmanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import mate.academy.taskmanagement.dto.CommentRequestDto;
import mate.academy.taskmanagement.dto.CommentResponseDto;
import mate.academy.taskmanagement.exception.CustomGlobalExceptionHandler;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {
    private static final String EMAIL = "owner@example.com";

    @Mock
    private CommentService commentService;

    @InjectMocks
    private CommentController commentController;

    private MockMvc mockMvc;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken(EMAIL, null);
        mockMvc = MockMvcBuilders.standaloneSetup(commentController)
                .setControllerAdvice(new CustomGlobalExceptionHandler())
                .build();
    }

    @Test
    void create_validBody_returnsCreated() throws Exception {
        when(commentService.create(eq(EMAIL), any(CommentRequestDto.class)))
                .thenReturn(response());

        mockMvc.perform(post("/api/comments")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":5,\"text\":\"Hello\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text").value("Hello"));
    }

    @Test
    void create_blankText_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/comments")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":5,\"text\":\"\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(commentService);
    }

    @Test
    void create_foreignTask_returnsNotFound() throws Exception {
        when(commentService.create(eq(EMAIL), any(CommentRequestDto.class)))
                .thenThrow(new EntityNotFoundException("Can't find task by id 5"));

        mockMvc.perform(post("/api/comments")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":5,\"text\":\"Hello\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getByTask_returnsComments() throws Exception {
        when(commentService.getByTask(EMAIL, 5L)).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/comments")
                        .principal(authentication)
                        .param("taskId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Hello"));
    }

    private CommentResponseDto response() {
        CommentResponseDto response = new CommentResponseDto();
        response.setId(1L);
        response.setText("Hello");
        return response;
    }
}
