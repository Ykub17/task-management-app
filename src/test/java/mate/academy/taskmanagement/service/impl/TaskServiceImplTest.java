package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {
    private static final String EMAIL = "owner@example.com";

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private LabelRepository labelRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void create_withAssigneeAndLabels_savesTaskAndNotifiesAssignee() {
        final Project project = new Project();
        final User assignee = user(2L);
        final Label label = new Label();
        final Task task = new Task();
        final TaskResponseDto expected = new TaskResponseDto();
        final TaskRequestDto request = request(2L, Set.of(3L));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(projectRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(project));
        when(taskMapper.toModel(request)).thenReturn(task);
        when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
        when(labelRepository.findAllById(Set.of(3L))).thenReturn(List.of(label));
        when(taskRepository.save(task)).thenReturn(task);
        when(taskMapper.toDto(task)).thenReturn(expected);

        TaskResponseDto actual = taskService.create(EMAIL, request);

        assertThat(actual).isSameAs(expected);
        assertThat(task.getProject()).isSameAs(project);
        assertThat(task.getAssignee()).isSameAs(assignee);
        assertThat(task.getLabels()).containsExactly(label);
        verify(notificationService).notifyTaskAssigned(task);
    }

    @Test
    void create_withoutAssigneeAndLabels_savesTaskWithEmptyLabels() {
        final Task task = new Task();
        final TaskRequestDto request = request(null, null);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(projectRepository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(new Project()));
        when(taskMapper.toModel(request)).thenReturn(task);
        when(taskRepository.save(task)).thenReturn(task);

        taskService.create(EMAIL, request);

        assertThat(task.getAssignee()).isNull();
        assertThat(task.getLabels()).isEmpty();
    }

    @Test
    void create_foreignOrMissingProject_throwsEntityNotFoundException() {
        final TaskRequestDto request = request(null, null);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(projectRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.create(EMAIL, request))
                .isInstanceOf(EntityNotFoundException.class);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void create_unknownAssignee_throwsEntityNotFoundException() {
        final TaskRequestDto request = request(2L, null);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(projectRepository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(new Project()));
        when(taskMapper.toModel(request)).thenReturn(new Task());
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.create(EMAIL, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_someLabelsMissing_throwsEntityNotFoundException() {
        final TaskRequestDto request = request(null, Set.of(3L));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(projectRepository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(new Project()));
        when(taskMapper.toModel(request)).thenReturn(new Task());
        when(labelRepository.findAllById(Set.of(3L))).thenReturn(List.of());

        assertThatThrownBy(() -> taskService.create(EMAIL, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getAllByProject_returnsTasksOfOwnedProject() {
        final Pageable pageable = PageRequest.of(0, 10);
        final Task task = new Task();
        final TaskResponseDto expected = new TaskResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(taskRepository.findAllByProjectIdAndProjectOwnerId(10L, 1L, pageable))
                .thenReturn(new PageImpl<>(List.of(task)));
        when(taskMapper.toDto(task)).thenReturn(expected);

        assertThat(taskService.getAllByProject(EMAIL, 10L, pageable)).containsExactly(expected);
    }

    @Test
    void getById_ownedTask_returnsDto() {
        final Task task = new Task();
        final TaskResponseDto expected = new TaskResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(taskRepository.findByIdAndProjectOwnerId(7L, 1L)).thenReturn(Optional.of(task));
        when(taskMapper.toDto(task)).thenReturn(expected);

        assertThat(taskService.getById(EMAIL, 7L)).isSameAs(expected);
    }

    @Test
    void getById_foreignOrMissingTask_throwsEntityNotFoundException() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(taskRepository.findByIdAndProjectOwnerId(7L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getById(EMAIL, 7L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_assigneeChanged_notifiesNewAssignee() {
        final Task task = new Task();
        task.setAssignee(user(5L));
        final TaskRequestDto request = request(2L, null);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(taskRepository.findByIdAndProjectOwnerId(7L, 1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L)));
        when(taskRepository.save(task)).thenReturn(task);

        taskService.update(EMAIL, 7L, request);

        verify(taskMapper).updateFromDto(request, task);
        verify(notificationService).notifyTaskAssigned(task);
    }

    @Test
    void update_assigneeUnchanged_doesNotNotify() {
        final Task task = new Task();
        task.setAssignee(user(2L));
        final TaskRequestDto request = request(2L, null);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(taskRepository.findByIdAndProjectOwnerId(7L, 1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L)));
        when(taskRepository.save(task)).thenReturn(task);

        taskService.update(EMAIL, 7L, request);

        verify(notificationService, never()).notifyTaskAssigned(any(Task.class));
    }

    @Test
    void delete_ownedTask_deletesIt() {
        final Task task = new Task();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(1L)));
        when(taskRepository.findByIdAndProjectOwnerId(7L, 1L)).thenReturn(Optional.of(task));

        taskService.delete(EMAIL, 7L);

        verify(taskRepository).delete(task);
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private TaskRequestDto request(Long assigneeId, Set<Long> labelIds) {
        TaskRequestDto request = new TaskRequestDto();
        request.setProjectId(10L);
        request.setAssigneeId(assigneeId);
        request.setLabelIds(labelIds);
        return request;
    }
}
