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
public class RepertoireTest {

    @Mock
    private RepertoireRepository repertoireRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @InjectMocks
    private RepertoireServiceImpl repertoireService;


    @Test
    @DisplayName("should throw exception if Movie does not exist")
    public void test1A() {
        var repertoire = getRepertoire();
        var movie = getMovie();
        repertoire.setMovie(movie);

        when(movieRepository.findByIdAndDeleted(eq(repertoire.getMovie().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> repertoireService.save(repertoire))
                .isInstanceOf(NotFoundMovieException.class);
    }

    @Test
    @DisplayName("should throw exception if CinemaHall does not exist")
    public void test1B() {
        var repertoire = getRepertoire();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        when(movieRepository.findByIdAndDeleted(eq(repertoire.getMovie().getId()), eq(false)))
                .thenReturn(Optional.of(movie));

        when(cinemaHallRepository.findByIdAndDeleted(eq(repertoire.getCinemaHall().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> repertoireService.save(repertoire))
                .isInstanceOf(NotFoundCinemaHallException.class);
    }


    @Test
    @DisplayName("should add Repertoire to the database")
    public void test1C() {
        var repertoire = getRepertoire();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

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
            repertoireService.save(repertoire);
        } catch (NotValidRepertoireException | NotFoundMovieException | NotFoundCinemaHallException e) {
            Assertions.fail("Unexpected error", e);
        }
        Assertions.assertTrue(executed[0], "Repertoire has not been saved");
    }

    @Test
    @DisplayName("should check if method has been invoked")
    public void test1D() {
        var repertoire = getRepertoire();
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        when(movieRepository.findByIdAndDeleted(eq(movie.getId()), eq(false)))
                .thenReturn(Optional.of(movie));

        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHall.getId()), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        when(repertoireRepository.findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                eq(repertoire.getDataTimeStart()), eq(repertoire.getMovie().getId()),
                eq(repertoire.getCinemaHall().getId()))
        ).thenReturn(Optional.empty());


        try {
            repertoireService.save(repertoire);
        } catch (NotValidRepertoireException | NotFoundMovieException | NotFoundCinemaHallException e) {
            Assertions.fail("Unexpected error", e);
        }

        Mockito.verify(repertoireRepository).save(any());
    }

    @Test
    @DisplayName("should throw exception if Repertoire does not exist")
    public void test2A() {
        var repertoireId = 1L;

        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> repertoireService.getById(repertoireId))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should return thr correct id")
    public void test2B() {
        var repertoireId = 1L;
        var repertoireDb = getRepertoireDb();

        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoireDb));

        Repertoire repertoireResponse;
        try {
            repertoireResponse = repertoireService.getById(repertoireId);
        } catch (NotFoundRepertoireException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        Assertions.assertEquals(repertoireId, repertoireResponse.getId());
    }

    @Test
    @DisplayName("should throw exception if Repertoire by id does not exist")
    public void test3A() {
        var repertoireId = 1L;
        var repertoire = getRepertoire();

        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> repertoireService.update(repertoireId, repertoire))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if Repertoire already exists in the database")
    public void test3D() {
        var repertoireId = 1L;
        var movie = getMovie();
        var cinemaHall = getCinemaHall();

        var repertoire = getRepertoire();
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);
        var repertoireDb = getRepertoireDb();

        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoire));

        when(repertoireRepository.findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                eq(repertoire.getDataTimeStart()), eq(repertoire.getMovie().getId()),
                eq(repertoire.getCinemaHall().getId()))
        ).thenReturn(Optional.of(repertoireDb));

        assertThatThrownBy(() -> repertoireService.update(repertoireId, repertoire))
                .isInstanceOf(NotValidRepertoireException.class);

    }

    @Test
    @DisplayName("should update the Repertoire")
    public void test4E() {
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

        Mockito.verify(repertoireRepository).save(repertoireDb);
    }

    @Test
    @DisplayName("should throw exception if can not find Repertoire by id")
    public void test5A() {
        var repertoireId = 1L;

        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> repertoireService.deleteById(repertoireId))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should save delete in the database and check if repertoire is deleted")
    public void test5B() {
        var repertoireId = 1L;
        var repertoire = getRepertoireDb();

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
    @DisplayName("should return correct amount of elements in page")
    public void tes6A() {
        var movieId = 1L;
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        when(repertoireRepository.findByMovie_IdAndDeleted(eq(movieId), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageByMovieId(movieId, pageable);

        // THEN
        Assertions.assertEquals(4, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return incorrect amount of elements in page")
    public void tes6B() {
        var movieId = 1L;
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        when(repertoireRepository.findByMovie_IdAndDeleted(eq(movieId), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageByMovieId(movieId, pageable);

        // THEN
        Assertions.assertNotEquals(5, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return correct amount of element in method")
    public void test7A() {
        LocalDate dateFrom = LocalDate.now().plusMonths(1);
        LocalDate dateTo = LocalDate.now();
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        when(repertoireRepository.findByDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(eq(dateFrom.atStartOfDay()),
                eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageInPeriod(dateFrom, dateTo, pageable);

        // THEN
        Assertions.assertEquals(4, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return incorrect amount of element in method")
    public void test7B() {
        LocalDate dateFrom = LocalDate.now().plusMonths(1);
        LocalDate dateTo = LocalDate.now();
        List<Repertoire> repertoires = new ArrayList<>(getRepertoireSet());
        Pageable pageable = PageRequest.of(0, 10);
        Page<Repertoire> repertoirePage = new PageImpl<>(repertoires);

        when(repertoireRepository.findByDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(eq(dateFrom.atStartOfDay()),
                eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(pageable)))
                .thenReturn(repertoirePage);

        Page<Repertoire> repertoirePageResult = repertoireService.getRepertoirePageInPeriod(dateFrom, dateTo, pageable);

        // THEN
        Assertions.assertNotEquals(5, repertoirePageResult.getSize());
    }

    @Test
    @DisplayName("should return correct amount of element in method")
    public void test18A() {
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
    @DisplayName("should return incorrect amount of elements")
    public void test1f() {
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
