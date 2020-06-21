package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.service.MovieService;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    @Override
    public Movie save(Movie movie) {
        Movie movieToReturn;

        Optional<Movie> optionalMovie = movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre());

        movieToReturn = optionalMovie.map(movieDb -> {
            Movie movieDbReturn = new Movie();
            try {
                movieDbReturn = getExistingMovie(movieDb);
            } catch (NotFoundMovieException e) {
                log.error("", e);
            }
            return movieDbReturn;
        }).orElseGet(() -> movie);

        return movieRepository.save(movieToReturn);
    }

    private Movie getExistingMovie(Movie movie) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre());

        if (optionalMovie.isPresent()) {
            if (optionalMovie.get().isDeleted()) {
                movie.setDeleted(false);
            }
        } else {
            throw new NotFoundMovieException("Given movie already exist in database");
        }
        return movie;

    }

    @Override
    public Movie update(Movie movie) throws NotValidMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(movie.getId(), false);

        return optionalMovie
                .map(movieDb -> {
                    movie.setCreatedBy(movieDb.getCreatedBy());
                    movie.setCreatedDate(movieDb.getCreatedDate());
                    return movieRepository.save(movie);
                }).orElseThrow(() -> new NotValidMovieException("Can not update movie"));
    }

    @Override
    public Movie getById(Long id) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(id, false);

        return optionalMovie
                .orElseThrow(() -> new NotFoundMovieException("Movie does not exist in database"));
    }

    @Override
    public void deleteById(Long id) {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(id, false);

        optionalMovie.ifPresent(movie -> {
            movie.setDeleted(true);
            movieRepository.save(movie);
        });
    }

    @Override
    public Page<Movie> getPage(Pageable pageable) {
        return movieRepository.findByAndDeleted(false, pageable);
    }

    @Override
    public Set<Movie> getAllMovies() {
        return movieRepository.findByAndDeleted(false);
    }
}
