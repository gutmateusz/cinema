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
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidCinemaException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.impl.CinemaServiceImpl;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CinemaTest {

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private CinemaServiceImpl cinemaService;


    @Test
    @DisplayName("should throw exception if cinema is not deleted")
    public void test1() {
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(false);

        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        // THEN
        assertThatThrownBy(() -> cinemaService.save(cinema))
                .isInstanceOf(NotValidCinemaException.class);
    }

    @Test
    @DisplayName("should add Cinema to database")
    public void test1a() {
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(true);

        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Cinema cinemaArg = invocation.getArgument(0);
            cinemaArg.setId(1L);
            executed[0] = true;
            return cinemaArg;
        }).when(cinemaRepository).save(any());

        try {
            cinemaService.save(cinema);
        } catch (NotValidCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "Cinema has not been saved");
    }

    @Test
    @DisplayName("should throw exception if can not find Cinema by id")
    public void test2() {
        var cinemaId = 1L;

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> cinemaService.getById(cinemaId))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should return Cinema by id")
    public void test2a() {
        var cinemaId = 1L;
        var cinema = getCinemaDb();

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        Cinema cinemaReturn;
        try {
            cinemaReturn = cinemaService.getById(cinemaId);
        } catch (NotFoundCinemaException e) {
            fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(cinema, cinemaReturn, "No Cinema with id");
    }

    @Test
    @DisplayName("should throw exception if method cinema exists in database")
    public void test3() {
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(false);

        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        // THEN
        assertThatThrownBy(() -> cinemaService.update(cinemaId, cinema))
                .isInstanceOf(NotValidCinemaException.class);
    }

    @Test
    @DisplayName("should throw exception if Cinema to update does not exist")
    public void test3a() {
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(true);

        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> cinemaService.update(cinemaId, cinema))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should call method only once")
    public void test3b() {
        var cinemaId = 1L;
        var cinema = getCinema();
        cinema.setName("MockedCinema");
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(true);

        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinemaDb));


        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Cinema cinemaArg = invocation.getArgument(0);
            cinemaArg.setName(cinema.getName());
            executed[0] = true;
            return cinemaArg;
        }).when(cinemaRepository).save(any());

        try {
            cinemaService.update(cinemaId, cinema);
        } catch (NotFoundCinemaException | NotValidCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "Cinema has not been updated");
    }

    @Test
    @DisplayName("should throw exception if can not find Cinema by Id in delete method")
    public void test4() {
        var cinemaId = 1L;

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());


        // THEN
        assertThatThrownBy(() -> cinemaService.deleteById(cinemaId))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should be invoke only once")
    public void test4a() {
        var cinemaId = 1L;
        var cinema = getCinemaDb();
        cinema.setDeleted(true);

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));


        try {
            cinemaService.deleteById(cinemaId);
        } catch (NotFoundCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(cinemaRepository, times(1)).save(any());
    }


    @Test
    @DisplayName("method should mark the given Cinema as deleted")
    public void test4b() {
        var cinemaId = 1L;
        var cinema = getCinemaDb();
        cinema.setDeleted(false);


        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        try {
            cinemaService.deleteById(cinemaId);
        } catch (NotFoundCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertTrue(cinema.isDeleted(), "");
    }


    @Test
    @DisplayName("should return correct amount of found results")
    public void test5() {
        // GIVEN
        var city = "mockedCity";

        Page<Cinema> foundPage = new PageImpl<>(getCinemaList());
        when(cinemaRepository.findByAddress_CityAndDeleted(eq(city), eq(false), any()))
                .thenReturn(foundPage);
        Pageable pageable = PageRequest.of(0, 20);

        // WHEN
        Page<Cinema> foundResult = cinemaService.getCinemaPage(city, pageable);

        // THEN
        Assertions.assertEquals(4, foundResult.getSize());
    }

    @Test
    @DisplayName("should return incorrect amount of found results")
    public void test5a() {
        // GIVEN
        var city = "mockedCity";

        Page<Cinema> foundPage = new PageImpl<>(getCinemaList());
        when(cinemaRepository.findByAddress_CityAndDeleted(eq(city), eq(false), any()))
                .thenReturn(foundPage);
        Pageable pageable = PageRequest.of(0, 20);

        // WHEN
        Page<Cinema> foundResult = cinemaService.getCinemaPage(city, pageable);

        // THEN
        Assertions.assertNotEquals(1, foundResult.getSize());
    }

    @Test
    @DisplayName("should return result of cinema can not be empty")
    public void test6a() {
        // GIVEN
        var city = "mockedCity";
        var resultSet = new HashSet<>(getCinemaList());

        when(cinemaRepository.findByAddress_CityAndDeleted(eq(city), eq(false)))
                .thenReturn(resultSet);

        // WHEN
        var resultService = cinemaService.findByCity(city);

        // THEN
        Assertions.assertNotNull(resultService, "Result set of Cinemas can not be null");
    }

    @Test
    @DisplayName("should return empty set of Cinema")
    public void test6b() {
        // GIVEN
        var city = "mockedCity";
        var resultSet = Collections.<Cinema>emptySet();

        when(cinemaRepository.findByAddress_CityAndDeleted(eq(city), eq(false)))
                .thenReturn(resultSet);

        // WHEN
        var resultService = cinemaService.findByCity(city);

        // THEN
        Assertions.assertTrue(resultService.isEmpty());
    }

    @Test
    @DisplayName("should return not empty set of Cinema")
    public void test7a() {
        // GIVEN

        var resultSet = new HashSet<>(getCinemaList());

        when(cinemaRepository.findByAndDeleted(eq(false)))
                .thenReturn(resultSet);

        // WHEN
        var resultService = cinemaService.getAllCinemas();

        // THEN
        Assertions.assertNotNull(resultService, "Result set of Cinemas can not be null");
    }

    @Test
    @DisplayName("should return empty set of Cinema")
    public void test7b() {
        // GIVEN
        var city = "mockedCity";
        var resultSet = Collections.<Cinema>emptySet();

        when(cinemaRepository.findByAndDeleted(eq(false)))
                .thenReturn(resultSet);

        // WHEN
        var resultService = cinemaService.getAllCinemas();

        // THEN
        Assertions.assertTrue(resultService.isEmpty());
    }


    private Cinema getCinema() {
        return Cinema.builder()
                .name("CinemaMock")
                .build();
    }

    private Cinema getCinemaDb() {
        return Cinema.builder()
                .name("CinemaMockDb")
                .id(1L)
                .build();
    }

    private List<Cinema> getCinemaList() {
        return List.of(
                Cinema.builder().id(1L).name("MockedCinema1").build(),
                Cinema.builder().id(2L).name("MockedCinema2").build(),
                Cinema.builder().id(3L).name("MockedCinema3").build(),
                Cinema.builder().id(4L).name("MockedCinema4").build()
        );
    }
}
