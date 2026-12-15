package mate.academy.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LabelRequestDto {
    @NotBlank
    private String name;
    @NotBlank
    private String color;
}
