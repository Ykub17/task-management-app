package mate.academy.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import mate.academy.taskmanagement.model.TaskPriority;
import mate.academy.taskmanagement.model.TaskStatus;

@Getter
@Setter
public class TaskRequestDto {
    @NotBlank
    private String name;
    private String description;
    @NotNull
    private TaskPriority priority;
    @NotNull
    private TaskStatus status;
    private LocalDate dueDate;
    @NotNull
    private Long projectId;
    private Long assigneeId;
    private Set<Long> labelIds;
}
