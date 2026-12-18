package mate.academy.taskmanagement.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.TaskRequestDto;
import mate.academy.taskmanagement.dto.TaskResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.mapper.TaskMapper;
import mate.academy.taskmanagement.model.Label;
import mate.academy.taskmanagement.model.Project;
import mate.academy.taskmanagement.model.Task;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.LabelRepository;
import mate.academy.taskmanagement.repository.ProjectRepository;
import mate.academy.taskmanagement.repository.TaskRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import mate.academy.taskmanagement.service.NotificationService;
import mate.academy.taskmanagement.service.TaskService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final LabelRepository labelRepository;
    private final NotificationService notificationService;

    @Override
    public TaskResponseDto create(String email, TaskRequestDto requestDto) {
        Long userId = findUser(email).getId();
        Project project = projectRepository.findByIdAndOwnerId(requestDto.getProjectId(), userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find project by id " + requestDto.getProjectId()));
        Task task = taskMapper.toModel(requestDto);
        task.setProject(project);
        task.setAssignee(findAssignee(requestDto.getAssigneeId()));
        task.setLabels(findLabels(requestDto.getLabelIds()));
        Task saved = taskRepository.save(task);
        notificationService.notifyTaskAssigned(saved);
        return taskMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDto> getAllByProject(String email, Long projectId,
            Pageable pageable) {
        Long userId = findUser(email).getId();
        return taskRepository.findAllByProjectIdAndProjectOwnerId(projectId, userId, pageable)
                .map(taskMapper::toDto)
                .getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponseDto getById(String email, Long id) {
        return taskMapper.toDto(findOwnedTask(email, id));
    }

    @Override
    public TaskResponseDto update(String email, Long id, TaskRequestDto requestDto) {
        Task task = findOwnedTask(email, id);
        final Long oldAssigneeId =
                task.getAssignee() == null ? null : task.getAssignee().getId();
        taskMapper.updateFromDto(requestDto, task);
        task.setAssignee(findAssignee(requestDto.getAssigneeId()));
        task.setLabels(findLabels(requestDto.getLabelIds()));
        Task saved = taskRepository.save(task);
        if (!Objects.equals(oldAssigneeId, requestDto.getAssigneeId())) {
            notificationService.notifyTaskAssigned(saved);
        }
        return taskMapper.toDto(saved);
    }

    @Override
    public void delete(String email, Long id) {
        taskRepository.delete(findOwnedTask(email, id));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by email " + email));
    }

    private Task findOwnedTask(String email, Long id) {
        return taskRepository.findByIdAndProjectOwnerId(id, findUser(email).getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find task by id " + id));
    }

    private User findAssignee(Long assigneeId) {
        if (assigneeId == null) {
            return null;
        }
        return userRepository.findById(assigneeId).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by id " + assigneeId));
    }

    private Set<Label> findLabels(Set<Long> labelIds) {
        if (labelIds == null || labelIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Label> labels = labelRepository.findAllById(labelIds);
        if (labels.size() != labelIds.size()) {
            throw new EntityNotFoundException("Some labels were not found: " + labelIds);
        }
        return new HashSet<>(labels);
    }
}
