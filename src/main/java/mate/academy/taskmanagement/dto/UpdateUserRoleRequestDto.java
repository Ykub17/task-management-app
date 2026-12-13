package mate.academy.taskmanagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import mate.academy.taskmanagement.model.RoleName;

@Getter
@Setter
public class UpdateUserRoleRequestDto {
    @NotNull
    private RoleName roleName;
}
