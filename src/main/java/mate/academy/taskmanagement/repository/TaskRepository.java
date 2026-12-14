package mate.academy.taskmanagement.repository;

import java.util.Optional;
import mate.academy.taskmanagement.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findAllByProjectIdAndProjectOwnerId(
            Long projectId, Long ownerId, Pageable pageable);

    Optional<Task> findByIdAndProjectOwnerId(Long id, Long ownerId);
}
