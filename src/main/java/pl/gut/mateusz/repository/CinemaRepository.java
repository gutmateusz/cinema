package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Cinema;

public interface CinemaRepository extends JpaRepository<Cinema, Long> {
}
