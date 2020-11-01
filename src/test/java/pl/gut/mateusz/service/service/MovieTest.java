package pl.gut.mateusz.service.service;

import org.assertj.core.util.Lists;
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
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.service.impl.MovieServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieServiceImpl movieService;


    @Test
    @DisplayName("should throw exception if Movie already exists in database")
    public void test1A() {
        var movie = getMovie();
        var movieDb = getMovieDb();
        movieDb.setDeleted(false);

        when(movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre()
        )).thenReturn(Optional.of(movieDb));

        // WHEN THEN
        assertThatThrownBy(() -> movieService.add(movie))
                .isInstanceOf(NotValidMovieException.class);
    }


    @Test
    @DisplayName("should invoke only once")
    public void test1B() {
        var movie = getMovie();

        when(movieRepository.findByTitleAndDurationAndReleaseDateAndGenre(
                movie.getTitle(), movie.getDuration(), movie.getReleaseDate(), movie.getGenre()
        )).thenReturn(Optional.empty());

        try {
            movieService.add(movie);
        } catch (NotValidMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        Mockito.verify(movieRepository).save(movie);
    }


    @Test
    @DisplayName("should throw exception if Movie does not exists")
    public void test2A() {
        var movieId = 1L;

        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> movieService.getById(movieId))
                .isInstanceOf(NotFoundMovieException.class);
    }


    @Test
    @DisplayName("should return movie by id")
    public void test2B() {
        var movieId = 1L;
        var movieDb = getMovieDb();

        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.getById(movieId);
        } catch (NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertEquals(movieId, movieDb.getId());
    }


    @Test
    @DisplayName("should throw exception if movie by id does not exist")
    public void test3A() {
        var movieId = 1L;
        var movie = getMovie();


        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> movieService.update(movieId, movie))
                .isInstanceOf(NotFoundMovieException.class);
    }


    @Test
    @DisplayName("should return the same id")
    public void test3B() {
        var movieId = 1L;
        var movie = getMovie();
        var movieDb = getMovieDb();


        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.update(movieId, movie);
        } catch (NotValidMovieException | NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertEquals(movieId, movieDb.getId());
    }


    @Test
    @DisplayName("should invoke only once")
    public void test3C() {
        var movieId = 1L;
        var movie = getMovie();
        var movieDb = getMovieDb();


        when(movieRepository.findByIdAndDeleted(eq(movieId), eq(false)))
                .thenReturn(Optional.of(movieDb));

        try {
            movieService.update(movieId, movie);
        } catch (NotValidMovieException | NotFoundMovieException e) {
            Assertions.fail("Unexpected error", e);
        }

        Mockito.verify(movieRepository, times(1)).save(any());
    }


    @Test
    @DisplayName("")
    public void test4A() {
        var customerId = 1L;
        List<Movie> movies = new ArrayList<>(getMovieSet());
        Page<Movie> foundPage = new PageImpl<>(movies);
        Pageable pageable = PageRequest.of(0, 10);

     when(movieRepository.findByAndDeleted(eq(false), eq(pageable))).thenReturn(foundPage);

     Assertions.assertNotNull(pageable);
    }


    @Test
    @DisplayName("should return 2 Addresses")
    public void test1d() {

    }


    @Test
    @DisplayName("")
    public void test123() {

    }

    private Movie getMovie() {
        return Movie
                .builder()
                .title("mockedTitle")
                .description("mockedDescription")
                .duration(90)
                .price(new BigDecimal("40"))
                .releaseDate(LocalDate.of(2000, 1, 1))
                .movieUrl("www.m=mockedUrl.com")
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
                .posterUrl("www.mockedPOstUrl.com")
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
                        .movieUrl("m=www.mockedUrl1.com")
                        .posterUrl("www.mockedPOstUrl.com")
                        .genre(Genre.ACTION)
                        .build(),

                Movie
                        .builder()
                        .id(2L)
                        .title("mockedTitle")
                        .description("mockedDescription")
                        .duration(60)
                        .price(new BigDecimal("50"))
                        .releaseDate(LocalDate.of(2000, 12, 1))
                        .movieUrl("www.m=mockedUrl2.com")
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
                        .movieUrl("www.m=mockedUrl3.com")
                        .posterUrl("www.mockedPOstUrl3.com")
                        .genre(Genre.COMEDY)
                        .build());

    }

}
