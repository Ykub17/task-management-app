package mate.academy.taskmanagement.repository;

import static org.assertj.core.api.Assertions.assertThat;

import mate.academy.taskmanagement.AbstractIntegrationTest;
import mate.academy.taskmanagement.model.RoleName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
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
class UserRepositoryTest extends AbstractIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;

    @Test
    void findByEmail_existingUser_returnsUser() {
        assertThat(userRepository.findByEmail("owner@test.com")).isPresent();
    }

    @Test
    void existsByEmail_unknownEmail_returnsFalse() {
        assertThat(userRepository.existsByEmail("nobody@test.com")).isFalse();
    }

    @Test
    void existsByUsername_existingUsername_returnsTrue() {
        assertThat(userRepository.existsByUsername("owner")).isTrue();
    }

    @Test
    void findByName_userRole_returnsRole() {
        assertThat(roleRepository.findByName(RoleName.ROLE_USER)).isPresent();
    }
}
