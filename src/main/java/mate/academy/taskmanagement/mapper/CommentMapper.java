package mate.academy.taskmanagement.mapper;

import mate.academy.taskmanagement.dto.CommentRequestDto;
import mate.academy.taskmanagement.dto.CommentResponseDto;
import mate.academy.taskmanagement.model.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    @Mapping(source = "task.id", target = "taskId")
    @Mapping(source = "user.id", target = "userId")
    CommentResponseDto toDto(Comment comment);

    @Mapping(target = "task", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "timestamp", ignore = true)
    Comment toModel(CommentRequestDto requestDto);
}
