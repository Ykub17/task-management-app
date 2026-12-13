package mate.academy.taskmanagement.service;

import mate.academy.taskmanagement.dto.UpdateUserRoleRequestDto;
import mate.academy.taskmanagement.dto.UserResponseDto;
import mate.academy.taskmanagement.dto.UserUpdateRequestDto;

public interface UserService {
    UserResponseDto getProfile(String email);

    UserResponseDto updateProfile(String email, UserUpdateRequestDto requestDto);

    UserResponseDto updateRole(Long id, UpdateUserRoleRequestDto requestDto);
}
