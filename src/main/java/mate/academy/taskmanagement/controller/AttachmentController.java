package mate.academy.taskmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.AttachmentResponseDto;
import mate.academy.taskmanagement.service.AttachmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
@Tag(name = "Attachments", description = "Task file attachments API (Dropbox storage)")
public class AttachmentController {
    private final AttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload an attachment",
            description = "Uploads a file to Dropbox and attaches it to a task")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "File uploaded successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found"),
            @ApiResponse(responseCode = "502", description = "Dropbox is not available")
    })
    public AttachmentResponseDto upload(Authentication authentication,
            @Parameter(description = "Task ID", example = "1") @RequestParam Long taskId,
            @Parameter(description = "File to upload (up to 10 MB)")
            @RequestParam MultipartFile file) {
        return attachmentService.upload(authentication.getName(), taskId, file);
    }

    @GetMapping
    @Operation(summary = "Get attachments of a task",
            description = "Returns attachments of the given task with temporary download links")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attachments retrieved successfully"),
            @ApiResponse(responseCode = "502", description = "Dropbox is not available")
    })
    public List<AttachmentResponseDto> getByTask(Authentication authentication,
            @Parameter(description = "Task ID", example = "1") @RequestParam Long taskId) {
        return attachmentService.getByTask(authentication.getName(), taskId);
    }
}
