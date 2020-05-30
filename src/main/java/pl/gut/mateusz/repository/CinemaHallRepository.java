package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.CinemaHall;

public interface CinemaHallRepository extends JpaRepository<CinemaHall, Long> {
}
