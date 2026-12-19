package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mate.academy.taskmanagement.dto.UpdateUserRoleRequestDto;
import mate.academy.taskmanagement.dto.UserResponseDto;
import mate.academy.taskmanagement.dto.UserUpdateRequestDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.exception.RegistrationException;
import mate.academy.taskmanagement.mapper.UserMapper;
import mate.academy.taskmanagement.model.Role;
import mate.academy.taskmanagement.model.RoleName;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.RoleRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    private static final String EMAIL = "test@example.com";
    private static final String USERNAME = "tester";

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getProfile_existingUser_returnsDto() {
        final User user = existingUser();
        final UserResponseDto expected = new UserResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(expected);

        assertThat(userService.getProfile(EMAIL)).isSameAs(expected);
    }

    @Test
    void getProfile_unknownUser_throwsEntityNotFoundException() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getProfile(EMAIL))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateProfile_sameEmailAndUsername_updatesUser() {
        final User user = existingUser();
        final UserUpdateRequestDto request = updateRequest(EMAIL, USERNAME);
        final UserResponseDto expected = new UserResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(expected);

        UserResponseDto actual = userService.updateProfile(EMAIL, request);

        assertThat(actual).isSameAs(expected);
        verify(userMapper).updateFromDto(request, user);
    }

    @Test
    void updateProfile_emailTaken_throwsRegistrationException() {
        final User user = existingUser();
        final UserUpdateRequestDto request = updateRequest("other@example.com", USERNAME);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("other@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateProfile(EMAIL, request))
                .isInstanceOf(RegistrationException.class);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateProfile_usernameTaken_throwsRegistrationException() {
        final User user = existingUser();
        final UserUpdateRequestDto request = updateRequest(EMAIL, "someoneelse");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("someoneelse")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateProfile(EMAIL, request))
                .isInstanceOf(RegistrationException.class);
    }

    @Test
    void updateRole_existingUserAndRole_replacesRoles() {
        final User user = existingUser();
        final Role adminRole = new Role();
        adminRole.setName(RoleName.ROLE_ADMIN);
        final UpdateUserRoleRequestDto request = new UpdateUserRoleRequestDto();
        request.setRoleName(RoleName.ROLE_ADMIN);
        final UserResponseDto expected = new UserResponseDto();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(RoleName.ROLE_ADMIN)).thenReturn(Optional.of(adminRole));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(expected);

        UserResponseDto actual = userService.updateRole(1L, request);

        assertThat(actual).isSameAs(expected);
        assertThat(user.getRoles()).containsExactly(adminRole);
    }

    @Test
    void updateRole_unknownUser_throwsEntityNotFoundException() {
        final UpdateUserRoleRequestDto request = new UpdateUserRoleRequestDto();
        request.setRoleName(RoleName.ROLE_ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateRole(1L, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateRole_unknownRole_throwsEntityNotFoundException() {
        final UpdateUserRoleRequestDto request = new UpdateUserRoleRequestDto();
        request.setRoleName(RoleName.ROLE_ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));
        when(roleRepository.findByName(RoleName.ROLE_ADMIN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateRole(1L, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    private User existingUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        user.setUsername(USERNAME);
        return user;
    }

    private UserUpdateRequestDto updateRequest(String email, String username) {
        UserUpdateRequestDto request = new UserUpdateRequestDto();
        request.setEmail(email);
        request.setUsername(username);
        request.setFirstName("Test");
        request.setLastName("User");
        return request;
    }
}
