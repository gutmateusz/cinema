package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.enums.Genre;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Optional<Movie> findByTitleAndDurationAndReleaseDateAndGenre(String title, Integer duration,
                                                                 LocalDate releaseDate, Genre genre);

    Optional<Movie> findByIdAndDeleted(Long id, boolean deleted);

    Page<Movie> findByAndDeleted(boolean deleted, Pageable pageable);

    Set<Movie> findByAndDeleted(boolean deleted);
}
