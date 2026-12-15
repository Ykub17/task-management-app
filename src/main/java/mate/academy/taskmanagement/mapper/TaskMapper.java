package mate.academy.taskmanagement.mapper;

import mate.academy.taskmanagement.dto.TaskRequestDto;
import mate.academy.taskmanagement.dto.TaskResponseDto;
import mate.academy.taskmanagement.model.Label;
import mate.academy.taskmanagement.model.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "assignee.id", target = "assigneeId")
    @Mapping(source = "labels", target = "labelIds")
    TaskResponseDto toDto(Task task);

    @Mapping(target = "project", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "labels", ignore = true)
    Task toModel(TaskRequestDto requestDto);

    @Mapping(target = "project", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "labels", ignore = true)
    void updateFromDto(TaskRequestDto requestDto, @MappingTarget Task task);

    default Long mapLabelToId(Label label) {
        return label.getId();
    }
}
