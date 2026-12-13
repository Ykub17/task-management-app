package mate.academy.taskmanagement.service.impl;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.UpdateUserRoleRequestDto;
import mate.academy.taskmanagement.dto.UserResponseDto;
import mate.academy.taskmanagement.dto.UserUpdateRequestDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.exception.RegistrationException;
import mate.academy.taskmanagement.mapper.UserMapper;
import mate.academy.taskmanagement.model.Role;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.RoleRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import mate.academy.taskmanagement.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getProfile(String email) {
        return userMapper.toDto(findByEmail(email));
    }

    @Override
    public UserResponseDto updateProfile(String email, UserUpdateRequestDto requestDto) {
        User user = findByEmail(email);
        if (!user.getEmail().equals(requestDto.getEmail())
                && userRepository.existsByEmail(requestDto.getEmail())) {
            throw new RegistrationException(
                    "User with this email already exists " + requestDto.getEmail()
            );
        }
        if (!user.getUsername().equals(requestDto.getUsername())
                && userRepository.existsByUsername(requestDto.getUsername())) {
            throw new RegistrationException(
                    "User with this username already exists " + requestDto.getUsername()
            );
        }
        userMapper.updateFromDto(requestDto, user);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserResponseDto updateRole(Long id, UpdateUserRoleRequestDto requestDto) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by id " + id));
        Role role = roleRepository.findByName(requestDto.getRoleName()).orElseThrow(
                () -> new EntityNotFoundException(
                        requestDto.getRoleName() + " role not found"));
        user.setRoles(Set.of(role));
        return userMapper.toDto(userRepository.save(user));
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by email " + email));
    }
}
