package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Customer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByIdAndDeleted(Long id, boolean deleted);

    Optional<Customer> findByNameAndSurnameAndBirthDateAndEmail(String name, String surname,
                                                                LocalDate birthDate, String email);

    Set<Customer> findByAndDeleted(boolean deleted);

    Optional<Customer> findByEmailAndDeleted(String email, boolean deleted);

    Optional<Customer> findByActivationCode(String activationCode);
}
