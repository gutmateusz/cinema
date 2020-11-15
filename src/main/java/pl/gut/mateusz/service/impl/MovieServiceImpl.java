package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.config.MovieCsvBatchConfig;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.service.MovieService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    public static final String MOVIE_DOES_NOT_EXIST_IN_DATABASE = "Movie does not exist in database";
    public static final String MOVIE_ALREADY_EXISTS_IN_DATABASE = "Movie already exists in database";
    private final MovieRepository movieRepository;
    private final MovieCsvBatchConfig movieCsvBatchConfig;
    private final JobLauncher jobLauncher;


    @Override
    public Movie add(Movie movie) throws NotValidMovieException {
        Movie movieToSave = resolveOrGetMovie(movie);
        singBasicFields(movie, movieToSave);

        return movieRepository.save(movieToSave);
    }

    @Override
    public Movie getById(Long id) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(id, false);

        return optionalMovie
                .orElseThrow(() -> new NotFoundMovieException(MOVIE_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Movie update(Long movieId, Movie movie) throws NotValidMovieException, NotFoundMovieException {
        Movie movieFromDb = getById(movieId);

        if (checkDuplicatedMovieForUpdate(movie, movieFromDb)) {
            checkIfMovieIsInDb(movie);
            movieFromDb.setTitle(movie.getTitle());
            movieFromDb.setDuration(movie.getDuration());
            movieFromDb.setReleaseDate(movie.getReleaseDate());
            movieFromDb = movie;
            singBasicFields(movie, movieFromDb);

        } else {
            singBasicFields(movie, movieFromDb);
        }

        return movieRepository.save(movieFromDb);
    }

    @Override
    public Page<Movie> getPage(Pageable pageable) {
        return movieRepository.findByAndDeleted(false, pageable);
    }

    @Override
    public void deleteById(Long id) throws NotFoundMovieException {
        Movie movie = getById(id);
        movie.setDeleted(true);

        movieRepository.save(movie);
    }

    @Override
    public Set<Movie> getAllMovies() {
        return movieRepository.findByAndDeleted(false);
    }

    @Override
    public Set<Movie> getMoviesByTitle(String title) {
        return movieRepository.getByTitleForAutoComplete(title, false);
    }

    @Override
    public void addMovieBatchProcessor(MultipartFile file) {
        Path path = Paths.get("C:\\firstFileName\\secondFileName\\thirdFileName\\", file.getOriginalFilename());
        try {
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            JobParameters jobID = new JobParametersBuilder().addString("JobID", String.valueOf(System.currentTimeMillis())).toJobParameters();

            jobLauncher.run(movieCsvBatchConfig.csvMovieJob(path.toString()), jobID);

        } catch (Exception e) {
            log.info(e.getMessage(), e);
        }
    }

    public Movie resolveOrGetMovie(Movie movie) throws NotValidMovieException {
        Movie movieToReturn;

        Optional<Movie> optionalMovie = movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre());

        if (optionalMovie.isPresent()) {
            movieToReturn = optionalMovie.get();
            if (movieToReturn.isDeleted()) {
                movieToReturn.setDeleted(false);
            } else {
                throw new NotValidMovieException(MOVIE_ALREADY_EXISTS_IN_DATABASE);
            }
        } else {
            movieToReturn = movie;
        }

        return movieToReturn;
    }

    public void checkIfMovieIsInDb(Movie movie) throws NotValidMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre());

        if (optionalMovie.isPresent()) {
            throw new NotValidMovieException(MOVIE_ALREADY_EXISTS_IN_DATABASE);
        }
    }

    private void singBasicFields(Movie movie, Movie movieFromDb) throws NotValidMovieException {
        movieFromDb.setDescription(movie.getDescription());
        movieFromDb.setPrice(movie.getPrice());
        movieFromDb.setPosterUrl(movie.getPosterUrl());
        movieFromDb.setMovieUrl(checkYouTubeLink(movie.getMovieUrl()));
    }

    private boolean checkDuplicatedMovieForUpdate(Movie movie, Movie movieFromDb) {
        return !movieFromDb.getTitle().equals(movie.getTitle()) ||
                !movieFromDb.getDuration().equals(movie.getDuration()) ||
                !movieFromDb.getReleaseDate().equals(movie.getReleaseDate()) ||
                !movieFromDb.getGenre().equals(movie.getGenre());
    }

    private String checkYouTubeLink(String link) throws NotValidMovieException {
        String regex = "https://www.youtube.com/watch?v";
        String[] array = link.split("=");

        if (!array[0].equals(regex)) {
            throw new NotValidMovieException("Wrong link for youTube trailer");
        }
        return link;
    }
}
