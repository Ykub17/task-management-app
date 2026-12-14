package mate.academy.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import mate.academy.taskmanagement.model.ProjectStatus;

@Getter
@Setter
public class ProjectRequestDto {
    @NotBlank
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    @NotNull
    private ProjectStatus status;
}
