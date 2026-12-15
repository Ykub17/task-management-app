package mate.academy.taskmanagement.service;

import java.util.List;
import mate.academy.taskmanagement.dto.LabelRequestDto;
import mate.academy.taskmanagement.dto.LabelResponseDto;
import org.springframework.data.domain.Pageable;

public interface LabelService {
    LabelResponseDto create(LabelRequestDto requestDto);

    List<LabelResponseDto> getAll(Pageable pageable);

    LabelResponseDto update(Long id, LabelRequestDto requestDto);

    void delete(Long id);
}
