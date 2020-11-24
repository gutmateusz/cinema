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
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.NotValidRepertoireException;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.impl.RepertoireServiceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepertoireTest {

    @Mock
    private RepertoireRepository repertoireRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @InjectMocks
    private RepertoireServiceImpl repertoireService;


    @Test
    @DisplayName("should throw exception if movie does not exist")
    void test1A() {
        // GIVEN
        var repertoire = getRepertoire();
        var movie = getMovie();
        repertoire.setMovie(movie);

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(repertoire.getMovie().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> repertoireService.add(repertoire))
                .isInstanceOf(NotFoundMovieException.class);
    }

    @Test
    @DisplayName("should throw exception if cinema hall does not exist")
    void test1B() {
        // GIVEN
        var repertoire = getRepertoire();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(repertoire.getMovie().getId()), eq(false)))
                .thenReturn(Optional.of(movie));

        when(cinemaHallRepository.findByIdAndDeleted(eq(repertoire.getCinemaHall().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> repertoireService.add(repertoire))
                .isInstanceOf(NotFoundCinemaHallException.class);
    }


    @Test
    @DisplayName("should add repertoire and check if method has been invoked")
    void test1C() {
        // GIVEN
        var repertoire = getRepertoire();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movie.getId()), eq(false)))
                .thenReturn(Optional.of(movie));

        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHall.getId()), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        when(repertoireRepository.findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                eq(repertoire.getDataTimeStart()), eq(repertoire.getMovie().getId()),
                eq(repertoire.getCinemaHall().getId()))
        ).thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Repertoire repertoireArg = invocation.getArgument(0);
            repertoireArg.setId(1L);
            executed[0] = true;
            return repertoireArg;
        }).when(repertoireRepository).save(any());

        try {
            repertoireService.add(repertoire);
        } catch (NotValidRepertoireException | NotFoundMovieException | NotFoundCinemaHallException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "repertoire has not been saved");
    }

    @Test
    @DisplayName("should check if repertoire has has been added and save method has been invoked only once")
    void test1D() {
        // GIVEN
        var repertoire = getRepertoire();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        // WHEN
        when(movieRepository.findByIdAndDeleted(eq(movie.getId()), eq(false)))
                .thenReturn(Optional.of(movie));

        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHall.getId()), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        when(repertoireRepository.findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                eq(repertoire.getDataTimeStart()), eq(repertoire.getMovie().getId()),
                eq(repertoire.getCinemaHall().getId()))
        ).thenReturn(Optional.empty());


        try {
            repertoireService.add(repertoire);
        } catch (NotValidRepertoireException | NotFoundMovieException | NotFoundCinemaHallException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(repertoireRepository).save(any());
    }

    @Test
    @DisplayName("should throw exception if repertoire does not exist")
    void test2A() {
        // GIVEN
        var repertoireId = 1L;

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> repertoireService.getById(repertoireId))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should return correct repertoire id")
    void test2B() {
        // GIVEN
        var repertoireId = 1L;
        var repertoireDb = getRepertoireDb();

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoireDb));

        Repertoire repertoireResponse;
        try {
            repertoireResponse = repertoireService.getById(repertoireId);
        } catch (NotFoundRepertoireException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(repertoireId, repertoireResponse.getId());
    }

    @Test
    @DisplayName("should throw exception if repertoire with id does not exist in update method")
    void test3A() {
        // GIVEN
        var repertoireId = 1L;
        var repertoire = getRepertoire();

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> repertoireService.update(repertoireId, repertoire))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if repertoire already exists in the database in update method")
    void test3B() {
        // GIVEN
        var repertoireId = 1L;
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        var repertoire = getRepertoire();
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);
        var repertoireDb = getRepertoireDb();

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoire));

        when(repertoireRepository.findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                eq(repertoire.getDataTimeStart()), eq(repertoire.getMovie().getId()),
                eq(repertoire.getCinemaHall().getId()))
        ).thenReturn(Optional.of(repertoireDb));

        // THEN
        assertThatThrownBy(() -> repertoireService.update(repertoireId, repertoire))
                .isInstanceOf(NotValidRepertoireException.class);
    }

    @Test
    @DisplayName("should update repertoire and check if save method has been invoked only once")
    void test3C() {
        // GIVEN
        var repertoireId = 1L;
        var repertoireDb = getRepertoireDb();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        repertoireDb.setMovie(movie);
        repertoireDb.setCinemaHall(cinemaHall);

        var repertoire = getRepertoire();
        repertoire.setDataTimeStart(LocalDateTime.now().plusHours(8));
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoireDb));

        when(repertoireRepository.findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                eq(repertoire.getDataTimeStart()), eq(repertoire.getMovie().getId()),
                eq(repertoire.getCinemaHall().getId()))
        ).thenReturn(Optional.empty());

        when(movieRepository.findByIdAndDeleted(eq(movie.getId()), eq(false)))
                .thenReturn(Optional.of(movie));

        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHall.getId()), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        try {
            repertoireService.update(repertoireId, repertoire);
        } catch (NotFoundCinemaHallException | NotFoundRepertoireException | NotValidRepertoireException | NotFoundMovieException e) {
            fail("Unexpected exception", e);
            return;
        }

        // THEN
        Mockito.verify(repertoireRepository).save(repertoireDb);
    }

    @Test
    @DisplayName("should throw exception if movie with id does not exist in delete method")
    void test4A() {
        // GIVEN
        var repertoireId = 1L;

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> repertoireService.deleteById(repertoireId))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should delete repertoire and check if save method has been invoked only once and if" +
            "repertoire is deleted")
    void test4B() {
        // GIVEN
        var repertoireId = 1L;
        var repertoire = getRepertoireDb();

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoire));

        try {
            repertoireService.deleteById(repertoireId);
        } catch (NotFoundRepertoireException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(repertoireRepository).save(eq(repertoire));
        Assertions.assertTrue(repertoire.isDeleted(), "Repertoire has not been soft deleted");
    }

    @Test
    @DisplayName("should check returned repertoire number on page by movie is correct")
    void tes5A() {
        // GIVEN
        var movieId = 1L;
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        // WHEN
        when(repertoireRepository.findByMovie_IdAndDeleted(eq(movieId), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageByMovieId(movieId, pageable);

        // THEN
        Assertions.assertEquals(4, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should check returned repertoire number on page by movie is incorrect")
    void tes5B() {
        // GIVEN
        var movieId = 1L;
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        // WHEN
        when(repertoireRepository.findByMovie_IdAndDeleted(eq(movieId), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageByMovieId(movieId, pageable);

        // THEN
        Assertions.assertNotEquals(5, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return correct repertoire number on page")
    void test6A() {
        // GIVEN
        LocalDate dateFrom = LocalDate.now().plusMonths(1);
        LocalDate dateTo = LocalDate.now();
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        // WHEN
        when(repertoireRepository.findByDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(eq(dateFrom.atStartOfDay()),
                eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageInPeriod(dateFrom, dateTo, pageable);

        // THEN
        Assertions.assertEquals(4, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return incorrect repertoire number on page")
    void test6B() {
        // GIVEN
        LocalDate dateFrom = LocalDate.now().plusMonths(1);
        LocalDate dateTo = LocalDate.now();
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        // WHEN
        when(repertoireRepository.findByDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(eq(dateFrom.atStartOfDay()),
                eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageInPeriod(dateFrom, dateTo, pageable);

        // THEN
        Assertions.assertNotEquals(5, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return correct repertoire number")
    void test7A() {
        var movieId = 1L;
        LocalDate date = LocalDate.now().plusMonths(1);
        Set<Repertoire> repertoires = getRepertoireSet();

        when(repertoireRepository.findByMovie_IdAndDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(
                eq(movieId), eq(date.atStartOfDay()), eq(date.atTime(LocalTime.MAX)), eq(false)))
                .thenReturn(repertoires);

        Set<Repertoire> repertoireSet = repertoireService.getByMovieIdAndDataTimeStartAndDeleted(movieId, date);

        Assertions.assertEquals(4, repertoireSet.size());
    }

    @Test
    @DisplayName("should return incorrect repertoire number")
    void test7B() {
        var movieId = 1L;
        LocalDate date = LocalDate.now().plusMonths(1);
        Set<Repertoire> repertoires = getRepertoireSet();

        when(repertoireRepository.findByMovie_IdAndDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(
                eq(movieId), eq(date.atStartOfDay()), eq(date.atTime(LocalTime.MAX)), eq(false)))
                .thenReturn(repertoires);

        Set<Repertoire> repertoireSet = repertoireService.getByMovieIdAndDataTimeStartAndDeleted(movieId, date);

        Assertions.assertNotEquals(5, repertoireSet.size());
    }

    private Repertoire getRepertoireDb() {
        return Repertoire.builder()
                .id(1L)
                .dataTimeStart(LocalDateTime.now().plusHours(3))
                .movie(getMovie())
                .cinemaHall(getCinemaHall())
                .build();
    }

    private Repertoire getRepertoire() {
        return Repertoire.builder()
                .dataTimeStart(LocalDateTime.now().plusHours(3))
                .build();
    }

    private Set<Repertoire> getRepertoireSet() {
        return Set.of(
                Repertoire.builder().id(1L).movie(getMovie()).build(),
                Repertoire.builder().id(2L).movie(getMovie()).build(),
                Repertoire.builder().id(3L).movie(getMovie()).build(),
                Repertoire.builder().id(4L).movie(getMovie()).build()
        );
    }

    private Movie getMovie() {
        return Movie.builder()
                .id(1L)
                .deleted(false)
                .build();
    }

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .id(1L)
                .deleted(false)
                .build();
    }
}
