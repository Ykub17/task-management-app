package mate.academy.taskmanagement.service.impl;

import com.dropbox.core.DbxException;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.FileMetadata;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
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
import mate.academy.taskmanagement.service.AttachmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {
    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final AttachmentMapper attachmentMapper;
    private final DbxClientV2 dropboxClient;

    @Override
    public AttachmentResponseDto upload(String email, Long taskId, MultipartFile file) {
        User user = findUser(email);
        Task task = taskRepository.findByIdAndProjectOwnerId(taskId, user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find task by id " + taskId));
        String filename = file.getOriginalFilename();
        String dropboxPath = "/" + UUID.randomUUID() + "_" + filename;
        FileMetadata metadata;
        try (InputStream inputStream = file.getInputStream()) {
            metadata = dropboxClient.files().uploadBuilder(dropboxPath)
                    .uploadAndFinish(inputStream);
        } catch (IOException | DbxException e) {
            throw new FileStorageException("Can't upload file to Dropbox", e);
        }
        Attachment attachment = new Attachment();
        attachment.setTask(task);
        attachment.setDropboxFileId(metadata.getId());
        attachment.setFilename(filename);
        attachment.setUploadDate(LocalDateTime.now());
        return toResponse(attachmentRepository.save(attachment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttachmentResponseDto> getByTask(String email, Long taskId) {
        User user = findUser(email);
        return attachmentRepository
                .findAllByTaskIdAndTaskProjectOwnerId(taskId, user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AttachmentResponseDto toResponse(Attachment attachment) {
        AttachmentResponseDto dto = attachmentMapper.toDto(attachment);
        try {
            dto.setDownloadUrl(dropboxClient.files()
                    .getTemporaryLink(attachment.getDropboxFileId()).getLink());
        } catch (DbxException e) {
            throw new FileStorageException("Can't get download link from Dropbox", e);
        }
        return dto;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by email " + email));
    }
}
