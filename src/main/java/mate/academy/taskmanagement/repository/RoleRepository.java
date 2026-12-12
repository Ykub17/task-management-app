package mate.academy.taskmanagement.repository;

import java.util.Optional;
import mate.academy.taskmanagement.model.Role;
import mate.academy.taskmanagement.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
