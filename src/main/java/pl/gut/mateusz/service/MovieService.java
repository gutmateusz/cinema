package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Movie;

import java.util.Set;

public interface MovieService {

    Movie save(Movie movie);

    Movie update(Movie movie);

    Movie getById(Long id);

    void deleteById(Long id);

    Page<Movie> getPage(Pageable pageable);

    Set<Movie> getAllMovies();
}
