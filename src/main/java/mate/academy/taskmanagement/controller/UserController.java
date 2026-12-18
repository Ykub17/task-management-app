package mate.academy.taskmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.UpdateUserRoleRequestDto;
import mate.academy.taskmanagement.dto.UserResponseDto;
import mate.academy.taskmanagement.dto.UserUpdateRequestDto;
import mate.academy.taskmanagement.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and roles API")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get my profile", description = "Returns the current user's profile")
    @ApiResponse(responseCode = "200", description = "Profile retrieved successfully")
    public UserResponseDto getProfile(Authentication authentication) {
        return userService.getProfile(authentication.getName());
    }

    @PutMapping("/me")
    @Operation(summary = "Update my profile", description = "Updates the current user's profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid profile data")
    })
    public UserResponseDto updateProfile(Authentication authentication,
                                         @RequestBody @Valid UserUpdateRequestDto requestDto) {
        return userService.updateProfile(authentication.getName(), requestDto);
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user role", description = "Changes a user's role (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated successfully"),
            @ApiResponse(responseCode = "403", description = "Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public UserResponseDto updateRole(
            @Parameter(description = "User ID", example = "1") @PathVariable Long id,
            @RequestBody @Valid UpdateUserRoleRequestDto requestDto) {
        return userService.updateRole(id, requestDto);
    }
}
