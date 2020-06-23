package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.service.MovieService;

import java.util.Optional;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    @Override
    public Movie save(Movie movie) throws NotFoundMovieException {
        Movie movieToSave;
        Optional<Movie> optionalMovie = movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre());

        if (optionalMovie.isPresent()) {
            movieToSave = optionalMovie.get();
            if (optionalMovie.get().isDeleted()) {
                movie.setDeleted(false);
            } else {
                throw new NotFoundMovieException("Movie already exists in database");
            }
        } else {
            movieToSave = movie;
        }
        return movieRepository.save(movieToSave);
    }

    @Override
    public Movie getById(Long id) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(id, false);

        return optionalMovie
                .orElseThrow(() -> new NotFoundMovieException("Movie does not exist in database"));
    }

    @Override
    public Movie update(Movie movie) throws NotFoundMovieException {
        Movie movieToUpdate = getById(movie.getId());
        movieToUpdate.setTitle(movie.getTitle());
        movieToUpdate.setDescription(movie.getDescription());
        movieToUpdate.setDuration(movie.getDuration());
        movieToUpdate.setReleaseDate(movie.getReleaseDate());
        movieToUpdate.setPrice(movie.getPrice());
        movieToUpdate.setGenre(movie.getGenre());

        return movieRepository.save(movieToUpdate);
    }

    @Override
    public void deleteById(Long id) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(id, false);

        optionalMovie.map(movie -> {
            movie.setDeleted(true);
            return movieRepository.save(movie);
        }).orElseThrow(() -> new NotFoundMovieException("Movie does not exists in database"));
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
