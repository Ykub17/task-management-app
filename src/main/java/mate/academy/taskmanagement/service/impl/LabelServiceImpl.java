package mate.academy.taskmanagement.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.taskmanagement.dto.LabelRequestDto;
import mate.academy.taskmanagement.dto.LabelResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.mapper.LabelMapper;
import mate.academy.taskmanagement.model.Label;
import mate.academy.taskmanagement.repository.LabelRepository;
import mate.academy.taskmanagement.service.LabelService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class LabelServiceImpl implements LabelService {
    private final LabelRepository labelRepository;
    private final LabelMapper labelMapper;

    @Override
    public LabelResponseDto create(LabelRequestDto requestDto) {
        Label label = labelMapper.toModel(requestDto);
        return labelMapper.toDto(labelRepository.save(label));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabelResponseDto> getAll(Pageable pageable) {
        return labelRepository.findAll(pageable)
                .map(labelMapper::toDto)
                .getContent();
    }

    @Override
    public LabelResponseDto update(Long id, LabelRequestDto requestDto) {
        Label label = findLabel(id);
        labelMapper.updateFromDto(requestDto, label);
        return labelMapper.toDto(labelRepository.save(label));
    }

    @Override
    public void delete(Long id) {
        labelRepository.delete(findLabel(id));
    }

    private Label findLabel(Long id) {
        return labelRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Can't find label by id " + id));
    }
}
