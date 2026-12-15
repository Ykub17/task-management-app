package mate.academy.taskmanagement.dto;

import java.time.LocalDate;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import mate.academy.taskmanagement.model.TaskPriority;
import mate.academy.taskmanagement.model.TaskStatus;

@Getter
@Setter
public class TaskResponseDto {
    private Long id;
    private String name;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDate dueDate;
    private Long projectId;
    private Long assigneeId;
    private Set<Long> labelIds;
}
