package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.LoyaltyCard;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface LoyaltyCardRepository extends JpaRepository<LoyaltyCard, Long> {
    Optional<LoyaltyCard> findByCustomer_IdAndDeleted(Long customerId, boolean deleted);

    Optional<LoyaltyCard> findByIdAndDeleted(Long id, boolean deleted);

    Page<LoyaltyCard> findByCustomer_Id(Long customerId, Pageable pageable);

    Set<LoyaltyCard> findByExpirationDateBeforeAndDeleted(LocalDate date, boolean deleted);
}
