package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import mate.academy.taskmanagement.dto.CommentRequestDto;
import mate.academy.taskmanagement.dto.CommentResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.mapper.CommentMapper;
import mate.academy.taskmanagement.model.Comment;
import mate.academy.taskmanagement.model.Task;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.CommentRepository;
import mate.academy.taskmanagement.repository.TaskRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {
    private static final String EMAIL = "owner@example.com";

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    @Test
    void create_ownedTask_setsTaskAuthorAndTimestamp() {
        final User user = owner();
        final Task task = new Task();
        final CommentRequestDto request = new CommentRequestDto();
        request.setTaskId(5L);
        final Comment comment = new Comment();
        final CommentResponseDto expected = new CommentResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(taskRepository.findByIdAndProjectOwnerId(5L, 1L)).thenReturn(Optional.of(task));
        when(commentMapper.toModel(request)).thenReturn(comment);
        when(commentRepository.save(comment)).thenReturn(comment);
        when(commentMapper.toDto(comment)).thenReturn(expected);

        CommentResponseDto actual = commentService.create(EMAIL, request);

        assertThat(actual).isSameAs(expected);
        assertThat(comment.getTask()).isSameAs(task);
        assertThat(comment.getUser()).isSameAs(user);
        assertThat(comment.getTimestamp()).isNotNull();
    }

    @Test
    void create_foreignOrMissingTask_throwsEntityNotFoundException() {
        final CommentRequestDto request = new CommentRequestDto();
        request.setTaskId(5L);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(taskRepository.findByIdAndProjectOwnerId(5L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.create(EMAIL, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_unknownUser_throwsEntityNotFoundException() {
        final CommentRequestDto request = new CommentRequestDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.create(EMAIL, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getByTask_returnsCommentsOfOwnedTask() {
        final Comment comment = new Comment();
        final CommentResponseDto expected = new CommentResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(commentRepository.findAllByTaskIdAndTaskProjectOwnerIdOrderByTimestampAsc(5L, 1L))
                .thenReturn(List.of(comment));
        when(commentMapper.toDto(comment)).thenReturn(expected);

        assertThat(commentService.getByTask(EMAIL, 5L)).containsExactly(expected);
    }

    @Test
    void getByTask_unknownUser_throwsEntityNotFoundException() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.getByTask(EMAIL, 5L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    private User owner() {
        User user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        return user;
    }
}
