package mate.academy.taskmanagement.mapper;

import mate.academy.taskmanagement.dto.ProjectRequestDto;
import mate.academy.taskmanagement.dto.ProjectResponseDto;
import mate.academy.taskmanagement.model.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProjectMapper {
    @Mapping(source = "owner.id", target = "ownerId")
    ProjectResponseDto toDto(Project project);

    Project toModel(ProjectRequestDto requestDto);

    void updateFromDto(ProjectRequestDto requestDto, @MappingTarget Project project);
}
