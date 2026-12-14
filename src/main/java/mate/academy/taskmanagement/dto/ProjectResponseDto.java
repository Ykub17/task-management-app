package mate.academy.taskmanagement.dto;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import mate.academy.taskmanagement.model.ProjectStatus;

@Getter
@Setter
public class ProjectResponseDto {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private ProjectStatus status;
    private Long ownerId;
}
