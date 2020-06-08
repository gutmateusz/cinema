package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Price;

import java.util.Optional;
import java.util.Set;

public interface PriceRepository extends JpaRepository<Price, Long> {

    Optional<Price> findByIdAndDeleted(Long id, boolean deleted);

    Set<Price> findByRepertoire_Movie_IdAndDeleted(Long movieId, boolean deleted);
}
