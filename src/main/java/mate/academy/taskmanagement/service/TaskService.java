package mate.academy.taskmanagement.service;

import java.util.List;
import mate.academy.taskmanagement.dto.TaskRequestDto;
import mate.academy.taskmanagement.dto.TaskResponseDto;
import org.springframework.data.domain.Pageable;

public interface TaskService {
    TaskResponseDto create(String email, TaskRequestDto requestDto);

    List<TaskResponseDto> getAllByProject(String email, Long projectId, Pageable pageable);

    TaskResponseDto getById(String email, Long id);

    TaskResponseDto update(String email, Long id, TaskRequestDto requestDto);

    void delete(String email, Long id);

}
