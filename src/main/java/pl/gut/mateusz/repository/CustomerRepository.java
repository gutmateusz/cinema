package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.gut.mateusz.domain.dao.Customer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByIdAndDeleted(Long id, boolean deleted);

    Optional<Customer> findByNameAndSurnameAndBirthDateAndEmail(String name, String surname,
                                                                LocalDate birthDate, String email);

    Page<Customer> findByAndDeleted(boolean deleted, Pageable pageable);

    Optional<Customer> findByEmailAndDeleted(String email, boolean deleted);

    Optional<Customer> findByActivationCode(String activationCode);

    @Query(value = "SELECT c " +
            "         FROM Customer c " +
            "         JOIN c.tickets t " +
            "         JOIN t.price p " +
            "        WHERE t.createdDate >= ?1 " +
            "          AND t.createdDate <= ?2 " +
            "          AND c.deleted = ?3 " +
            "        GROUP BY c.id" +
            "       HAVING sum(p.pricePln) > ?4 " +
            "        ")
    List<Customer> getProfitableCustomers(LocalDateTime dateFrom, LocalDateTime dateTo, boolean deleted, BigDecimal promotionBias);


    @Query(value = "SELECT c " +
            "FROM Customer c " +
            "WHERE c.email LIKE %?1% " +
            "AND c.deleted = ?2 ")
    Set<Customer> findByEmailAutoComplete(String email, boolean deleted);
}
