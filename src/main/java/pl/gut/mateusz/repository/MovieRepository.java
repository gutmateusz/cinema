package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {
}
