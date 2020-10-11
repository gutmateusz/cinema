package pl.gut.mateusz.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;

import java.util.Set;

public interface MovieService {
    @CachePut(cacheNames = "movie", key = "#result.id")
    Movie save(Movie movie) throws NotValidMovieException;

    @CachePut(cacheNames = "movie", key = "#result.id")
    Movie update(Long movieId, Movie movie) throws NotValidMovieException, NotFoundMovieException;

    @Cacheable(cacheNames = "movie", key = "#id")
    Movie getById(Long id) throws NotFoundMovieException;

    @CacheEvict(cacheNames = "movie", key = "#id")
    void deleteById(Long id) throws NotFoundMovieException;

    Page<Movie> getPage(Pageable pageable);

    Set<Movie> getAllMovies();

    Set<Movie> getMoviesByTitle(String title);

    void addMovieBatchProcessor(MultipartFile file);
}
