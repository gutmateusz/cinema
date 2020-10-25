package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.CinemaHall;

import java.util.Optional;
import java.util.Set;

public interface CinemaHallRepository extends JpaRepository<CinemaHall, Long> {

    Optional<CinemaHall> findByNameAndWidthAndHeightAndCinema_Id(String name, Integer width, Integer height, Long cinemaId);

    Optional<CinemaHall> findByNameAndCinema_Id(String name, Long cinemaId);

    Optional<CinemaHall> findByIdAndDeleted(Long id, boolean deleted);

    Set<CinemaHall> findByDeletedAndCinema_Id(boolean deleted, Long cinemaId);

    Page<CinemaHall> findByCinema_IdAndDeleted(Long cinemaId, boolean deleted, Pageable pageable);
}
