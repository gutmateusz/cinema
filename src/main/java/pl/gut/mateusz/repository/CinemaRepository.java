package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Cinema;

import java.util.Optional;
import java.util.Set;

public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    Optional<Cinema> findByIdAndDeleted(Long id, boolean deleted);

    Optional<Cinema> findByName(String name);

    Page<Cinema> findByAddress_CityAndDeleted(String city, boolean deleted, Pageable pageable);



    Set<Cinema> findByAddress_CityAndDeleted(String city, boolean deleted);

    Set<Cinema> findByAndDeleted(boolean deleted);
}
