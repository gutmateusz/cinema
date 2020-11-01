package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Repertoire;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

public interface RepertoireRepository extends JpaRepository<Repertoire, Long> {

    Optional<Repertoire> findByDataTimeStartAndMovie_IdAndCinemaHall_Id(LocalDateTime localDataTime,
                                                                        Long movieId, Long cinemaHallId);

    Optional<Repertoire> findByIdAndDeleted(Long id, boolean deleted);

    Page<Repertoire> findByMovie_IdAndDeleted(Long movieId, boolean deleted, Pageable pageable);

    Page<Repertoire> findByDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(LocalDateTime startDate,
                                                                              LocalDateTime endDate,
                                                                              boolean deleted,
                                                                              Pageable pageable);

    Set<Repertoire> findByMovie_IdAndDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(Long movieId,
                                                                                        LocalDateTime startDate,
                                                                                        LocalDateTime endDate,
                                                                                        boolean deleted
    );
}
