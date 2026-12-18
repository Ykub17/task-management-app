package mate.academy.taskmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.TaskRequestDto;
import mate.academy.taskmanagement.dto.TaskResponseDto;
import mate.academy.taskmanagement.service.TaskService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management API")
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a task",
            description = "Creates a task in a project and notifies the assignee by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Task created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid task data"),
            @ApiResponse(responseCode = "404", description = "Project, assignee or label not found")
    })
    public TaskResponseDto create(Authentication authentication,
            @RequestBody @Valid TaskRequestDto requestDto) {
        return taskService.create(authentication.getName(), requestDto);
    }

    @GetMapping
    @Operation(summary = "Get tasks by project",
            description = "Returns a paginated list of tasks of the given project")
    @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully")
    public List<TaskResponseDto> getAllByProject(Authentication authentication,
            @Parameter(description = "Project ID", example = "1") @RequestParam Long projectId,
            Pageable pageable) {
        return taskService.getAllByProject(authentication.getName(), projectId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID", description = "Returns a task by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Task retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    public TaskResponseDto getById(Authentication authentication,
            @Parameter(description = "Task ID", example = "1") @PathVariable Long id) {
        return taskService.getById(authentication.getName(), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task",
            description = "Updates a task. A new assignee is notified by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Task updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid task data"),
            @ApiResponse(responseCode = "404", description = "Task, assignee or label not found")
    })
    public TaskResponseDto update(Authentication authentication,
            @Parameter(description = "Task ID", example = "1") @PathVariable Long id,
            @RequestBody @Valid TaskRequestDto requestDto) {
        return taskService.update(authentication.getName(), id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a task", description = "Deletes a task by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Task deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    public void delete(Authentication authentication,
            @Parameter(description = "Task ID", example = "1") @PathVariable Long id) {
        taskService.delete(authentication.getName(), id);
    }
}
