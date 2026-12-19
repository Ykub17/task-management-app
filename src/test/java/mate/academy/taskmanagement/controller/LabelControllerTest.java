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
import mate.academy.taskmanagement.dto.LabelRequestDto;
import mate.academy.taskmanagement.dto.LabelResponseDto;
import mate.academy.taskmanagement.exception.CustomGlobalExceptionHandler;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.service.LabelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class LabelControllerTest {
    private static final String VALID_BODY = "{\"name\":\"bug\",\"color\":\"#ff0000\"}";

    @Mock
    private LabelService labelService;

    @InjectMocks
    private LabelController labelController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(labelController)
                .setControllerAdvice(new CustomGlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void create_validBody_returnsCreated() throws Exception {
        when(labelService.create(any(LabelRequestDto.class))).thenReturn(response());

        mockMvc.perform(post("/api/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("bug"));
    }

    @Test
    void create_blankName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"color\":\"#ff0000\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(labelService);
    }

    @Test
    void getAll_returnsLabels() throws Exception {
        when(labelService.getAll(any(Pageable.class))).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/labels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].color").value("#ff0000"));
    }

    @Test
    void update_validBody_returnsOk() throws Exception {
        when(labelService.update(eq(1L), any(LabelRequestDto.class))).thenReturn(response());

        mockMvc.perform(put("/api/labels/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_missingLabel_returnsNotFound() throws Exception {
        when(labelService.update(eq(99L), any(LabelRequestDto.class)))
                .thenThrow(new EntityNotFoundException("Can't find label by id 99"));

        mockMvc.perform(put("/api/labels/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_existingLabel_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/labels/1"))
                .andExpect(status().isNoContent());

        verify(labelService).delete(1L);
    }

    private LabelResponseDto response() {
        LabelResponseDto response = new LabelResponseDto();
        response.setId(1L);
        response.setName("bug");
        response.setColor("#ff0000");
        return response;
    }
}
