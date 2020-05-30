package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Employee;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmailAndDeleted(String email, boolean deleted);
}
