package mate.academy.taskmanagement.service;

import java.util.List;
import mate.academy.taskmanagement.dto.CommentRequestDto;
import mate.academy.taskmanagement.dto.CommentResponseDto;

public interface CommentService {
    CommentResponseDto create(String email, CommentRequestDto requestDto);

    List<CommentResponseDto> getByTask(String email, Long taskId);
}
