package mate.academy.taskmanagement.mapper;

import mate.academy.taskmanagement.dto.AttachmentResponseDto;
import mate.academy.taskmanagement.model.Attachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {
    @Mapping(source = "task.id", target = "taskId")
    @Mapping(target = "downloadUrl", ignore = true)
    AttachmentResponseDto toDto(Attachment attachment);
}
