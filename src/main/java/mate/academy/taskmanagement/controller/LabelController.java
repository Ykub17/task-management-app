package mate.academy.taskmanagement.controller;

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
public class LabelController {
    private final LabelService labelService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LabelResponseDto create(@RequestBody @Valid LabelRequestDto requestDto) {
        return labelService.create(requestDto);
    }

    @GetMapping
    public List<LabelResponseDto> getAll(Pageable pageable) {
        return labelService.getAll(pageable);
    }

    @PutMapping("/{id}")
    public LabelResponseDto update(@PathVariable Long id,
                                   @RequestBody @Valid LabelRequestDto requestDto) {
        return labelService.update(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        labelService.delete(id);
    }
}
