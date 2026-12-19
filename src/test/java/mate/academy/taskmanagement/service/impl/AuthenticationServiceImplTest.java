package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mate.academy.taskmanagement.dto.UserLoginRequestDto;
import mate.academy.taskmanagement.dto.UserLoginResponseDto;
import mate.academy.taskmanagement.dto.UserRegistrationRequestDto;
import mate.academy.taskmanagement.dto.UserResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.exception.RegistrationException;
import mate.academy.taskmanagement.mapper.UserMapper;
import mate.academy.taskmanagement.model.Role;
import mate.academy.taskmanagement.model.RoleName;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.RoleRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import mate.academy.taskmanagement.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {
    private static final String EMAIL = "test@example.com";
    private static final String USERNAME = "tester";
    private static final String PASSWORD = "password123";

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    void register_validRequest_savesUserWithEncodedPasswordAndUserRole() {
        final UserRegistrationRequestDto request = registrationRequest();
        final User user = new User();
        final Role role = new Role();
        role.setName(RoleName.ROLE_USER);
        final UserResponseDto expected = new UserResponseDto();
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userMapper.toModel(request)).thenReturn(user);
        when(passwordEncoder.encode(PASSWORD)).thenReturn("encoded");
        when(roleRepository.findByName(RoleName.ROLE_USER)).thenReturn(Optional.of(role));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(expected);

        UserResponseDto actual = authenticationService.register(request);

        assertThat(actual).isSameAs(expected);
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(user.getRoles()).containsExactly(role);
    }

    @Test
    void register_emailAlreadyExists_throwsRegistrationException() {
        final UserRegistrationRequestDto request = registrationRequest();
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authenticationService.register(request))
                .isInstanceOf(RegistrationException.class)
                .hasMessageContaining(EMAIL);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_usernameAlreadyExists_throwsRegistrationException() {
        final UserRegistrationRequestDto request = registrationRequest();
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(userRepository.existsByUsername(USERNAME)).thenReturn(true);

        assertThatThrownBy(() -> authenticationService.register(request))
                .isInstanceOf(RegistrationException.class)
                .hasMessageContaining(USERNAME);
    }

    @Test
    void register_userRoleMissing_throwsEntityNotFoundException() {
        final UserRegistrationRequestDto request = registrationRequest();
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userMapper.toModel(request)).thenReturn(new User());
        when(passwordEncoder.encode(PASSWORD)).thenReturn("encoded");
        when(roleRepository.findByName(RoleName.ROLE_USER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.register(request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void login_validCredentials_returnsToken() {
        final UserLoginRequestDto request = new UserLoginRequestDto();
        request.setEmail(EMAIL);
        request.setPassword(PASSWORD);
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(EMAIL, PASSWORD));
        when(jwtUtil.generateToken(EMAIL)).thenReturn("jwt-token");

        UserLoginResponseDto response = authenticationService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
    }

    private UserRegistrationRequestDto registrationRequest() {
        UserRegistrationRequestDto request = new UserRegistrationRequestDto();
        request.setEmail(EMAIL);
        request.setUsername(USERNAME);
        request.setPassword(PASSWORD);
        request.setFirstName("Test");
        request.setLastName("User");
        return request;
    }
}
