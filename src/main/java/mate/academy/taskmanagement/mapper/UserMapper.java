package mate.academy.taskmanagement.mapper;

import mate.academy.taskmanagement.dto.UserRegistrationRequestDto;
import mate.academy.taskmanagement.dto.UserResponseDto;
import mate.academy.taskmanagement.dto.UserUpdateRequestDto;
import mate.academy.taskmanagement.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponseDto toDto(User user);

    User toModel(UserRegistrationRequestDto requestDto);

    void updateFromDto(UserUpdateRequestDto requestDto, @MappingTarget User user);
}
