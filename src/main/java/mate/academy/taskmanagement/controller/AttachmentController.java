package mate.academy.taskmanagement.controller;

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
public class AttachmentController {
    private final AttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AttachmentResponseDto upload(Authentication authentication,
                                        @RequestParam Long taskId,
                                        @RequestParam MultipartFile file) {
        return attachmentService.upload(authentication.getName(), taskId, file);
    }

    @GetMapping
    public List<AttachmentResponseDto> getByTask(Authentication authentication,
                                                 @RequestParam Long taskId) {
        return attachmentService.getByTask(authentication.getName(), taskId);
    }
}
