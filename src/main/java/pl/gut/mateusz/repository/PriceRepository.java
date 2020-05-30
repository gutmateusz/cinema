package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Price;

public interface PriceRepository extends JpaRepository<Price, Long> {
}
