package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import mate.academy.taskmanagement.dto.ProjectRequestDto;
import mate.academy.taskmanagement.dto.ProjectResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.mapper.ProjectMapper;
import mate.academy.taskmanagement.model.Project;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.ProjectRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {
    private static final String EMAIL = "owner@example.com";

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void create_validRequest_setsOwnerAndSaves() {
        final User owner = owner();
        final ProjectRequestDto request = new ProjectRequestDto();
        final Project project = new Project();
        final ProjectResponseDto expected = new ProjectResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner));
        when(projectMapper.toModel(request)).thenReturn(project);
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toDto(project)).thenReturn(expected);

        ProjectResponseDto actual = projectService.create(EMAIL, request);

        assertThat(actual).isSameAs(expected);
        assertThat(project.getOwner()).isSameAs(owner);
    }

    @Test
    void create_unknownUser_throwsEntityNotFoundException() {
        final ProjectRequestDto request = new ProjectRequestDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(projectMapper.toModel(request)).thenReturn(new Project());

        assertThatThrownBy(() -> projectService.create(EMAIL, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getAll_returnsOnlyOwnProjects() {
        final Pageable pageable = PageRequest.of(0, 10);
        final Project project = new Project();
        final ProjectResponseDto expected = new ProjectResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(projectRepository.findAllByOwnerId(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(project)));
        when(projectMapper.toDto(project)).thenReturn(expected);

        List<ProjectResponseDto> actual = projectService.getAll(EMAIL, pageable);

        assertThat(actual).containsExactly(expected);
    }

    @Test
    void getById_ownedProject_returnsDto() {
        final Project project = new Project();
        final ProjectResponseDto expected = new ProjectResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(projectRepository.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.of(project));
        when(projectMapper.toDto(project)).thenReturn(expected);

        assertThat(projectService.getById(EMAIL, 5L)).isSameAs(expected);
    }

    @Test
    void getById_foreignOrMissingProject_throwsEntityNotFoundException() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(projectRepository.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getById(EMAIL, 5L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("5");
    }

    @Test
    void update_ownedProject_updatesAndSaves() {
        final Project project = new Project();
        final ProjectRequestDto request = new ProjectRequestDto();
        final ProjectResponseDto expected = new ProjectResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(projectRepository.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toDto(project)).thenReturn(expected);

        ProjectResponseDto actual = projectService.update(EMAIL, 5L, request);

        assertThat(actual).isSameAs(expected);
        verify(projectMapper).updateFromDto(request, project);
    }

    @Test
    void delete_ownedProject_deletesIt() {
        final Project project = new Project();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(projectRepository.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.of(project));

        projectService.delete(EMAIL, 5L);

        verify(projectRepository).delete(project);
    }

    private User owner() {
        User user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        return user;
    }
}
