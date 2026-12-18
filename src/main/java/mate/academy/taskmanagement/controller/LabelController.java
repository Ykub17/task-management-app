package mate.academy.taskmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.LabelRequestDto;
import mate.academy.taskmanagement.dto.LabelResponseDto;
import mate.academy.taskmanagement.service.LabelService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/labels")
@RequiredArgsConstructor
@Tag(name = "Labels", description = "Label management API")
public class LabelController {
    private final LabelService labelService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a label", description = "Creates a new label")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Label created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid label data")
    })
    public LabelResponseDto create(@RequestBody @Valid LabelRequestDto requestDto) {
        return labelService.create(requestDto);
    }

    @GetMapping
    @Operation(summary = "Get all labels", description = "Returns a paginated list of labels")
    @ApiResponse(responseCode = "200", description = "Labels retrieved successfully")
    public List<LabelResponseDto> getAll(Pageable pageable) {
        return labelService.getAll(pageable);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a label", description = "Updates an existing label")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Label updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid label data"),
            @ApiResponse(responseCode = "404", description = "Label not found")
    })
    public LabelResponseDto update(
            @Parameter(description = "Label ID", example = "1") @PathVariable Long id,
            @RequestBody @Valid LabelRequestDto requestDto) {
        return labelService.update(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a label", description = "Deletes a label by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Label deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Label not found")
    })
    public void delete(
            @Parameter(description = "Label ID", example = "1") @PathVariable Long id) {
        labelService.delete(id);
    }
}
