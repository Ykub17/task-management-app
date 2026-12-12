package mate.academy.taskmanagement.service.impl;

import java.util.Set;
import lombok.RequiredArgsConstructor;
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
import mate.academy.taskmanagement.service.AuthenticationService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public UserResponseDto register(UserRegistrationRequestDto request)
            throws RegistrationException {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RegistrationException(
                    "User with this email already exists " + request.getEmail()
            );
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RegistrationException(
                    "User with this username already exists " + request.getUsername()
            );
        }

        User user = userMapper.toModel(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new EntityNotFoundException(
                        RoleName.ROLE_USER + " role not found"
                ));

        user.setRoles(Set.of(userRole));

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserLoginResponseDto login(UserLoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String token = jwtUtil.generateToken(authentication.getName());

        UserLoginResponseDto response = new UserLoginResponseDto();
        response.setToken(token);

        return response;
    }
}
