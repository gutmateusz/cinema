package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.service.impl.MovieServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieServiceImpl movieService;


    @Test
    @DisplayName("should throw exception if movie already exists")
    void test1A() {
        // GIVE
        var movie = getMovie();
        var movieDb = getMovieDb();
        movieDb.setDeleted(false);

        // WHEN
        when(movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre()
        )).thenReturn(Optional.of(movieDb));

        // WHEN
        assertThatThrownBy(() -> movieService.add(movie))
                .isInstanceOf(NotValidMovieException.class);
    }


    @Test
    @DisplayName("should add movie and invoke method save")
    void test1B() {
        // GIVEN
        var movie = getMovie();

        // WHEN
        when(movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre()
        )).thenReturn(Optional.empty());

        try {
            movieService.add(movie);
        } catch (NotValidMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(movieRepository).save(movie);
    }


    @Test
    @DisplayName("should throw exception if movie does not exists")
    void test2A() {
        // GIVEN
        var movieId = 1L;

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> movieService.getById(movieId))
                .isInstanceOf(NotFoundMovieException.class);
    }


    @Test
    @DisplayName("should return correct id")
    void test2B() {
        // GIVEN
        var movieId = 1L;
        var movieDb = getMovieDb();

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.getById(movieId);
        } catch (NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertEquals(movieId, movieDb.getId());
    }


    @Test
    @DisplayName("should throw exception if movie does not exist")
    void test3A() {
        // GIVEN
        var movieId = 1L;
        var movie = getMovie();

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> movieService.update(movieId, movie))
                .isInstanceOf(NotFoundMovieException.class);
    }

    @Test
    @DisplayName("should check updated movie return correct id")
    void test3B() {
        // GIVEN
        var movieId = 1L;
        var movie = getMovie();
        var movieDb = getMovieDb();

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.update(movieId, movie);
        } catch (NotValidMovieException | NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertEquals(movieId, movieDb.getId());
    }

    @Test
    @DisplayName("should update movie and check if save method has been invoked only once")
    void test3C() {
        // GIVEN
        var movieId = 1L;
        var movie = getMovie();
        var movieDb = getMovieDb();

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.update(movieId, movie);
        } catch (NotValidMovieException | NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(movieRepository, times(1)).save(any());
    }


    @Test
    @DisplayName("should return correct employee number on page")
    void test4A() {
        // GIVEN
        List<Movie> movies = new ArrayList<>(getMovieSet());
        Page<Movie> foundPage = new PageImpl<>(movies);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(movieRepository.findByAndDeleted(false, pageable))
                .thenReturn(foundPage);

        Page<Movie> foundPageResult = movieService.getPage(pageable);

        // THEN
        Assertions.assertEquals(3, foundPageResult.getSize());
    }


    @Test
    @DisplayName("should return wrong employee number on page")
    void test4B() {
        //GIVEN
        List<Movie> movies = new ArrayList<>(getMovieSet());
        Page<Movie> foundPage = new PageImpl<>(movies);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(movieRepository.findByAndDeleted(false, pageable))
                .thenReturn(foundPage);

        Page<Movie> foundPageResult = movieService.getPage(pageable);

        // THEN
        Assertions.assertNotEquals(4, foundPageResult.getSize());
    }


    @Test
    @DisplayName("should check if movie is deleted")
    void test5A() {
        // GIVEN
        var movieId = 1L;
        var movieDb = getMovieDb();

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.deleteById(movieId);
        } catch (NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(movieDb.isDeleted());
    }

    @Test
    @DisplayName("should check if resulted set is not null")
    void test6A() {
        // GIVEN
        Set<Movie> movies = getMovieSet();

        // WHEN
        when(movieRepository.findByAndDeleted(eq(false)))
                .thenReturn(movies);

        Set<Movie> resultedMovies = movieService.getAllMovies();

        // THEN
        Assertions.assertNotNull(resultedMovies);
    }

    @Test
    @DisplayName("should check if movie number on page is correct")
    void test6B() {
        // GIVEN
        Set<Movie> movies = getMovieSet();

        // WHEN
        when(movieRepository.findByAndDeleted(eq(false)))
                .thenReturn(movies);

        Set<Movie> resultedMovies = movieService.getAllMovies();

        // THEN
        Assertions.assertEquals(3, resultedMovies.size());
    }


    @Test
    @DisplayName("should check if movie number on page is correct")
    void test7A() {
        // GIVEN
        var movie = getMovieDb();
        Set<Movie> movies = new HashSet<>();
        movies.add(movie);

        // WHEN
        when(movieRepository.getByTitleForAutoComplete(eq(movie.getTitle()), eq(false)))
                .thenReturn(movies);

        Set<Movie> resultedMovies = movieService.getMoviesByTitle(movie.getTitle());

        // THEN
        Assertions.assertEquals(1, resultedMovies.size());
    }

    @Test
    @DisplayName("should check if resulted movie number is correct")
    void test7B() {
        // GIVEN
        var movie = getMovieDb();
        Set<Movie> movies = new HashSet<>();
        movies.add(movie);

        // WHEN
        when(movieRepository.getByTitleForAutoComplete(eq(movie.getTitle()), eq(false)))
                .thenReturn(movies);

        Set<Movie> resultedMovies = movieService.getMoviesByTitle(movie.getTitle());

        // THEN
        Assertions.assertNotEquals(2, resultedMovies.size());
    }

    private Movie getMovie() {
        return Movie
                .builder()
                .title("mockedTitle")
                .description("mockedDescription")
                .duration(90)
                .price(new BigDecimal("40"))
                .releaseDate(LocalDate.of(2000, 1, 1))
                .movieUrl("https://www.youtube.com/watch?v=mocked1")
                .posterUrl("www.mockedPOstUrl.com")
                .genre(Genre.ACTION)
                .build();
    }

    private Movie getMovieDb() {
        return Movie
                .builder()
                .id(1L)
                .title("mockedTitleDb")
                .description("mockedDescriptionDb")
                .duration(90)
                .price(new BigDecimal("40"))
                .releaseDate(LocalDate.of(2000, 1, 1))
                .movieUrl("www.m=mockedUrl.com")
                .posterUrl("https://www.youtube.com/watch?v=mocked2")
                .genre(Genre.ACTION)
                .build();
    }

    private Set<Movie> getMovieSet() {
        return Set.of(
                Movie
                        .builder()
                        .id(1L)
                        .title("mockedTitle")
                        .description("mockedDescription")
                        .duration(90)
                        .price(new BigDecimal("40"))
                        .releaseDate(LocalDate.of(2000, 1, 1))
                        .movieUrl("https://www.youtube.com/watch?v=mocked3")
                        .posterUrl("www.mockedPOstUrl.com")
                        .genre(Genre.ACTION)
                        .build(),

                Movie
                        .builder()
                        .id(2L)
                        .title("mockedTitle2")
                        .description("mockedDescription")
                        .duration(60)
                        .price(new BigDecimal("50"))
                        .releaseDate(LocalDate.of(2000, 12, 1))
                        .movieUrl("https://www.youtube.com/watch?v=mocked4")
                        .posterUrl("www.mockedPOstUrl2.com")
                        .genre(Genre.THRILLER)
                        .build(),

                Movie
                        .builder()
                        .id(3L)
                        .title("mockedTitle3")
                        .description("mockedDescription3")
                        .duration(90)
                        .price(new BigDecimal("30"))
                        .releaseDate(LocalDate.of(2000, 11, 1))
                        .movieUrl("https://www.youtube.com/watch?v=mocked5")
                        .posterUrl("www.mockedPOstUrl3.com")
                        .genre(Genre.COMEDY)
                        .build());
    }
}
