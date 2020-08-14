package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;

import java.util.Set;

public interface MovieService {
    Movie save(Movie movie) throws NotValidMovieException;

    Movie update(Movie movie) throws NotValidMovieException, NotFoundMovieException;

    Movie getById(Long id) throws NotFoundMovieException;

    void deleteById(Long id) throws NotFoundMovieException;

    Page<Movie> getPage(Pageable pageable);

    Set<Movie> getAllMovies();
}
