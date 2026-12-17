package mate.academy.taskmanagement.repository;

import java.util.List;
import mate.academy.taskmanagement.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findAllByTaskIdAndTaskProjectOwnerId(Long taskId, Long ownerId);
}
