package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
