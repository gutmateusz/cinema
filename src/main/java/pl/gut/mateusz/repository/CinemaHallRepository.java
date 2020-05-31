package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.CinemaHall;

import java.util.Optional;
import java.util.Set;

public interface CinemaHallRepository extends JpaRepository<CinemaHall, Long> {

    Optional<CinemaHall> findByNameAndCinema_IdAndCinema_Deleted(String name, Long cinemaId, boolean isCinemaDeleted);

    Optional<CinemaHall> findByIdAndDeleted(Long id, boolean deleted);

    Set<CinemaHall> findByCinema_IdAndDeleted(Long cinemaId, boolean deleted);
}
