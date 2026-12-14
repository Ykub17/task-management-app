package mate.academy.taskmanagement.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.ProjectRequestDto;
import mate.academy.taskmanagement.dto.ProjectResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.mapper.ProjectMapper;
import mate.academy.taskmanagement.model.Project;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.ProjectRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import mate.academy.taskmanagement.service.ProjectService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    @Override
    public ProjectResponseDto create(String email, ProjectRequestDto requestDto) {
        Project project = projectMapper.toModel(requestDto);
        project.setOwner(findUser(email));
        return projectMapper.toDto(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAll(String email, Pageable pageable) {
        return projectRepository.findAllByOwnerId(findUser(email).getId(), pageable)
                .map(projectMapper::toDto)
                .getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDto getById(String email, Long id) {
        return projectMapper.toDto(findOwnedProject(email, id));
    }

    @Override
    public ProjectResponseDto update(String email, Long id, ProjectRequestDto requestDto) {
        Project project = findOwnedProject(email, id);
        projectMapper.updateFromDto(requestDto, project);
        return projectMapper.toDto(projectRepository.save(project));
    }

    @Override
    public void delete(String email, Long id) {
        projectRepository.delete(findOwnedProject(email, id));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by email " + email));
    }

    private Project findOwnedProject(String email, Long id) {
        return projectRepository.findByIdAndOwnerId(id, findUser(email).getId()).orElseThrow(
                () -> new EntityNotFoundException("Can't find project by id " + id));
    }
}
