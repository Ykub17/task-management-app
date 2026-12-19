package mate.academy.taskmanagement.repository;

import static org.assertj.core.api.Assertions.assertThat;

import mate.academy.taskmanagement.AbstractIntegrationTest;
import mate.academy.taskmanagement.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/cleanup.sql", "/sql/insert-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
@Sql(
        scripts = "/sql/cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
)
class TaskRepositoryTest extends AbstractIntegrationTest {
    @Autowired
    private TaskRepository taskRepository;

    @Test
    void findAllByProjectIdAndProjectOwnerId_returnsTasks() {
        final Page<Task> actual = taskRepository.findAllByProjectIdAndProjectOwnerId(
                9001L, 9001L, PageRequest.of(0, 10));

        assertThat(actual.getContent()).hasSize(1);
        assertThat(actual.getContent().get(0).getName()).isEqualTo("Test task");
    }

    @Test
    void findAllByProjectIdAndProjectOwnerId_foreignProject_returnsEmpty() {
        final Page<Task> actual = taskRepository.findAllByProjectIdAndProjectOwnerId(
                9002L, 9001L, PageRequest.of(0, 10));

        assertThat(actual.getContent()).isEmpty();
    }

    @Test
    void findByIdAndProjectOwnerId_foreignTask_returnsEmpty() {
        assertThat(taskRepository.findByIdAndProjectOwnerId(9002L, 9001L)).isEmpty();
    }
}
