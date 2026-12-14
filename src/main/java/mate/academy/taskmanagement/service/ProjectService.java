package mate.academy.taskmanagement.service;

import java.util.List;
import mate.academy.taskmanagement.dto.ProjectRequestDto;
import mate.academy.taskmanagement.dto.ProjectResponseDto;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
    ProjectResponseDto create(String email, ProjectRequestDto requestDto);

    List<ProjectResponseDto> getAll(String email, Pageable pageable);

    ProjectResponseDto getById(String email, Long id);

    ProjectResponseDto update(String email, Long id, ProjectRequestDto requestDto);

    void delete(String email, Long id);
}
