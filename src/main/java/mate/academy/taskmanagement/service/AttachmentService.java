package mate.academy.taskmanagement.service;

import java.util.List;
import mate.academy.taskmanagement.dto.AttachmentResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface AttachmentService {
    AttachmentResponseDto upload(String email, Long taskId, MultipartFile file);

    List<AttachmentResponseDto> getByTask(String email, Long taskId);
}
