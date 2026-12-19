package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import mate.academy.taskmanagement.dto.LabelRequestDto;
import mate.academy.taskmanagement.dto.LabelResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.mapper.LabelMapper;
import mate.academy.taskmanagement.model.Label;
import mate.academy.taskmanagement.repository.LabelRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class LabelServiceImplTest {
    @Mock
    private LabelRepository labelRepository;

    @Mock
    private LabelMapper labelMapper;

    @InjectMocks
    private LabelServiceImpl labelService;

    @Test
    void create_validRequest_savesLabel() {
        final LabelRequestDto request = new LabelRequestDto();
        final Label label = new Label();
        final LabelResponseDto expected = new LabelResponseDto();
        when(labelMapper.toModel(request)).thenReturn(label);
        when(labelRepository.save(label)).thenReturn(label);
        when(labelMapper.toDto(label)).thenReturn(expected);

        assertThat(labelService.create(request)).isSameAs(expected);
    }

    @Test
    void getAll_returnsPageContent() {
        final Pageable pageable = PageRequest.of(0, 10);
        final Label label = new Label();
        final LabelResponseDto expected = new LabelResponseDto();
        when(labelRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(label)));
        when(labelMapper.toDto(label)).thenReturn(expected);

        assertThat(labelService.getAll(pageable)).containsExactly(expected);
    }

    @Test
    void update_existingLabel_updatesAndSaves() {
        final Label label = new Label();
        final LabelRequestDto request = new LabelRequestDto();
        final LabelResponseDto expected = new LabelResponseDto();
        when(labelRepository.findById(1L)).thenReturn(Optional.of(label));
        when(labelRepository.save(label)).thenReturn(label);
        when(labelMapper.toDto(label)).thenReturn(expected);

        LabelResponseDto actual = labelService.update(1L, request);

        assertThat(actual).isSameAs(expected);
        verify(labelMapper).updateFromDto(request, label);
    }

    @Test
    void update_missingLabel_throwsEntityNotFoundException() {
        final LabelRequestDto request = new LabelRequestDto();
        when(labelRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> labelService.update(1L, request))
                .isInstanceOf(EntityNotFoundException.class);
        verify(labelRepository, never()).save(any(Label.class));
    }

    @Test
    void delete_existingLabel_deletesIt() {
        final Label label = new Label();
        when(labelRepository.findById(1L)).thenReturn(Optional.of(label));

        labelService.delete(1L);

        verify(labelRepository).delete(label);
    }

    @Test
    void delete_missingLabel_throwsEntityNotFoundException() {
        when(labelRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> labelService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
