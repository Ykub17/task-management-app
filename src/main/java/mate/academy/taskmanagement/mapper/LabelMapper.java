package mate.academy.taskmanagement.mapper;

import mate.academy.taskmanagement.dto.LabelRequestDto;
import mate.academy.taskmanagement.dto.LabelResponseDto;
import mate.academy.taskmanagement.model.Label;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LabelMapper {
    LabelResponseDto toDto(Label label);

    Label toModel(LabelRequestDto requestDto);

    void updateFromDto(LabelRequestDto requestDto, @MappingTarget Label label);
}
