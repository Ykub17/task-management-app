package mate.academy.taskmanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import mate.academy.taskmanagement.dto.AttachmentResponseDto;
import mate.academy.taskmanagement.exception.CustomGlobalExceptionHandler;
import mate.academy.taskmanagement.exception.FileStorageException;
import mate.academy.taskmanagement.service.AttachmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class AttachmentControllerTest {
    private static final String EMAIL = "owner@example.com";

    @Mock
    private AttachmentService attachmentService;

    @InjectMocks
    private AttachmentController attachmentController;

    private MockMvc mockMvc;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken(EMAIL, null);
        mockMvc = MockMvcBuilders.standaloneSetup(attachmentController)
                .setControllerAdvice(new CustomGlobalExceptionHandler())
                .build();
    }

    @Test
    void upload_validFile_returnsCreated() throws Exception {
        when(attachmentService.upload(eq(EMAIL), eq(5L), any(MultipartFile.class)))
                .thenReturn(response());

        mockMvc.perform(multipart("/api/attachments")
                        .file(file())
                        .param("taskId", "5")
                        .principal(authentication))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.filename").value("a.txt"))
                .andExpect(jsonPath("$.downloadUrl").value("https://dropbox.test/link"));
    }

    @Test
    void upload_dropboxFails_returnsBadGateway() throws Exception {
        when(attachmentService.upload(eq(EMAIL), eq(5L), any(MultipartFile.class)))
                .thenThrow(new FileStorageException("Can't upload file to Dropbox",
                        new RuntimeException("boom")));

        mockMvc.perform(multipart("/api/attachments")
                        .file(file())
                        .param("taskId", "5")
                        .principal(authentication))
                .andExpect(status().isBadGateway());
    }

    @Test
    void getByTask_returnsAttachments() throws Exception {
        when(attachmentService.getByTask(EMAIL, 5L)).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/attachments")
                        .principal(authentication)
                        .param("taskId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].filename").value("a.txt"));
    }

    private MockMultipartFile file() {
        return new MockMultipartFile("file", "a.txt", "text/plain", "hello".getBytes());
    }

    private AttachmentResponseDto response() {
        AttachmentResponseDto response = new AttachmentResponseDto();
        response.setId(1L);
        response.setFilename("a.txt");
        response.setDownloadUrl("https://dropbox.test/link");
        return response;
    }
}
