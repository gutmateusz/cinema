package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Employee;

import java.time.LocalDate;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmailAndDeleted(String email, boolean deleted);

    Optional<Employee> findByNameAndSurnameAndBirthDateAndEmail(String name, String surname, LocalDate birthDate, String email);

    Optional<Employee> findByIdAndDeleted(Long id, boolean deleted);

    Page<Employee> findByCinema_IdAndDeleted(Long cinemaId, boolean deleted, Pageable pageable);

    Page<Employee> findByAndDeleted(boolean deleted, Pageable pageable);
}
