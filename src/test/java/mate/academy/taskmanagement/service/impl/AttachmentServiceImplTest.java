package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dropbox.core.DbxException;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.FileMetadata;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import mate.academy.taskmanagement.dto.AttachmentResponseDto;
import mate.academy.taskmanagement.exception.EntityNotFoundException;
import mate.academy.taskmanagement.exception.FileStorageException;
import mate.academy.taskmanagement.mapper.AttachmentMapper;
import mate.academy.taskmanagement.model.Attachment;
import mate.academy.taskmanagement.model.Task;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.repository.AttachmentRepository;
import mate.academy.taskmanagement.repository.TaskRepository;
import mate.academy.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceImplTest {
    private static final String EMAIL = "owner@example.com";
    private static final String FILE_ID = "id:abc";
    private static final String LINK = "https://dropbox.test/link";

    @Mock
    private AttachmentRepository attachmentRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AttachmentMapper attachmentMapper;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private DbxClientV2 dropboxClient;

    @InjectMocks
    private AttachmentServiceImpl attachmentService;

    @Test
    void upload_ownedTask_storesFileAndSavesAttachment() throws Exception {
        final MockMultipartFile file = new MockMultipartFile(
                "file", "photo.png", "image/png", "data".getBytes());
        final FileMetadata metadata = mock(FileMetadata.class);
        final AttachmentResponseDto dto = new AttachmentResponseDto();
        when(metadata.getId()).thenReturn(FILE_ID);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(taskRepository.findByIdAndProjectOwnerId(5L, 1L))
                .thenReturn(Optional.of(new Task()));
        when(dropboxClient.files().uploadBuilder(anyString())
                .uploadAndFinish(any(InputStream.class))).thenReturn(metadata);
        when(attachmentRepository.save(any(Attachment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(attachmentMapper.toDto(any(Attachment.class))).thenReturn(dto);
        when(dropboxClient.files().getTemporaryLink(FILE_ID).getLink()).thenReturn(LINK);

        final AttachmentResponseDto actual = attachmentService.upload(EMAIL, 5L, file);

        ArgumentCaptor<Attachment> captor = ArgumentCaptor.forClass(Attachment.class);
        verify(attachmentRepository).save(captor.capture());
        assertThat(captor.getValue().getFilename()).isEqualTo("photo.png");
        assertThat(captor.getValue().getDropboxFileId()).isEqualTo(FILE_ID);
        assertThat(captor.getValue().getUploadDate()).isNotNull();
        assertThat(actual.getDownloadUrl()).isEqualTo(LINK);
    }

    @Test
    void upload_foreignOrMissingTask_throwsEntityNotFoundException() {
        final MockMultipartFile file = new MockMultipartFile(
                "file", "photo.png", "image/png", "data".getBytes());
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(taskRepository.findByIdAndProjectOwnerId(5L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attachmentService.upload(EMAIL, 5L, file))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void upload_dropboxFails_throwsFileStorageException() throws Exception {
        final MockMultipartFile file = new MockMultipartFile(
                "file", "photo.png", "image/png", "data".getBytes());
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(taskRepository.findByIdAndProjectOwnerId(5L, 1L))
                .thenReturn(Optional.of(new Task()));
        when(dropboxClient.files().uploadBuilder(anyString())
                .uploadAndFinish(any(InputStream.class))).thenThrow(new DbxException("boom"));

        assertThatThrownBy(() -> attachmentService.upload(EMAIL, 5L, file))
                .isInstanceOf(FileStorageException.class);
    }

    @Test
    void getByTask_returnsAttachmentsWithDownloadLinks() throws Exception {
        final Attachment attachment = new Attachment();
        attachment.setDropboxFileId(FILE_ID);
        final AttachmentResponseDto dto = new AttachmentResponseDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(attachmentRepository.findAllByTaskIdAndTaskProjectOwnerId(5L, 1L))
                .thenReturn(List.of(attachment));
        when(attachmentMapper.toDto(attachment)).thenReturn(dto);
        when(dropboxClient.files().getTemporaryLink(FILE_ID).getLink()).thenReturn(LINK);

        List<AttachmentResponseDto> actual = attachmentService.getByTask(EMAIL, 5L);

        assertThat(actual).hasSize(1);
        assertThat(actual.get(0).getDownloadUrl()).isEqualTo(LINK);
    }

    @Test
    void getByTask_linkRequestFails_throwsFileStorageException() throws Exception {
        final Attachment attachment = new Attachment();
        attachment.setDropboxFileId(FILE_ID);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(attachmentRepository.findAllByTaskIdAndTaskProjectOwnerId(5L, 1L))
                .thenReturn(List.of(attachment));
        when(attachmentMapper.toDto(attachment)).thenReturn(new AttachmentResponseDto());
        when(dropboxClient.files().getTemporaryLink(FILE_ID))
                .thenThrow(new DbxException("boom"));

        assertThatThrownBy(() -> attachmentService.getByTask(EMAIL, 5L))
                .isInstanceOf(FileStorageException.class);
    }

    private User user() {
        User user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        return user;
    }
}
