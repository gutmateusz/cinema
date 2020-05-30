package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.LoyaltyCard;

public interface LoyaltyCardRepository extends JpaRepository<LoyaltyCard, Long> {
}
