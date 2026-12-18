package mate.academy.taskmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.ProjectRequestDto;
import mate.academy.taskmanagement.dto.ProjectResponseDto;
import mate.academy.taskmanagement.service.ProjectService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management API")
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a project", description = "Creates a new project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Project created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid project data")
    })
    public ProjectResponseDto create(Authentication authentication,
                                     @RequestBody @Valid ProjectRequestDto requestDto) {
        return projectService.create(authentication.getName(), requestDto);
    }

    @GetMapping
    @Operation(summary = "Get all projects",
            description = "Returns a paginated list of the current user's projects")
    @ApiResponse(responseCode = "200", description = "Projects retrieved successfully")
    public List<ProjectResponseDto> getAll(Authentication authentication, Pageable pageable) {
        return projectService.getAll(authentication.getName(), pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID", description = "Returns a project by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ProjectResponseDto getById(Authentication authentication,
            @Parameter(description = "Project ID", example = "1") @PathVariable Long id) {
        return projectService.getById(authentication.getName(), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project", description = "Updates an existing project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid project data"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ProjectResponseDto update(Authentication authentication,
            @Parameter(description = "Project ID", example = "1") @PathVariable Long id,
            @RequestBody @Valid ProjectRequestDto requestDto) {
        return projectService.update(authentication.getName(), id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a project", description = "Deletes a project by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Project deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public void delete(Authentication authentication,
            @Parameter(description = "Project ID", example = "1") @PathVariable Long id) {
        projectService.delete(authentication.getName(), id);
    }
}
