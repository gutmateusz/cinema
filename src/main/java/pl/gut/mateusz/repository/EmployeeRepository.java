package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Employee;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmailAndDeleted(String email, boolean deleted);

    Optional<Employee> findByNameAndSurnameAndBirthDate(String name, String surname, LocalDate birthDate);

    //  Optional<Employee> findByEmailAndRolesContainsAndDeleted(String email, String role, boolean deleted);

    Optional<Employee> findByIdAndDeleted(Long id, boolean deleted);

    Set<Employee> findByAndDeleted(boolean deleted);

    Page<Employee> findByAndDeleted(boolean deleted, Pageable pageable);
}
