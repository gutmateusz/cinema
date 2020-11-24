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
class CinemaTest {

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private CinemaServiceImpl cinemaService;


    @Test
    @DisplayName("should throw exception if cinema already exists")
    void test1A() {
        // GIVEN
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(false);

        // WHEN
        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        // THEN
        assertThatThrownBy(() -> cinemaService.add(cinema))
                .isInstanceOf(NotValidCinemaException.class);
    }

    @Test
    @DisplayName("should add cinema and invoke method")
    void test1B() {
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
            cinemaService.add(cinema);
        } catch (NotValidCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "cinema has not been saved");
    }

    @Test
    @DisplayName("should throw exception cinema does not exist")
    void test2A() {
        // GIVEN
        var cinemaId = 1L;

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> cinemaService.getById(cinemaId))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should return correct cinema")
    void test2B() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinemaDb();

        // WHEN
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
        Assertions.assertEquals(cinema.getId(), cinemaReturn.getId(), "No cinema with id");
    }

    @Test
    @DisplayName("should throw exception if method cinema already exists")
    void test3A() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(false);

        // WHEN
        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        // THEN
        assertThatThrownBy(() -> cinemaService.update(cinemaId, cinema))
                .isInstanceOf(NotValidCinemaException.class);
    }

    @Test
    @DisplayName("should throw exception if cinema to update does not exist")
    void test3B() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(true);

        // WHEN
        when(cinemaRepository.findByName(cinema.getName()))
                .thenReturn(Optional.of(cinemaDb));

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> cinemaService.update(cinemaId, cinema))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should update cinema and invoke save method only once")
    void test3C() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        cinema.setName("MockedCinema");
        var cinemaDb = getCinemaDb();
        cinemaDb.setDeleted(true);

        // WHEN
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
    @DisplayName("should throw exception if cinema for to delete does not exist")
    void test4A() {
        // GIVEN
        var cinemaId = 1L;

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> cinemaService.deleteById(cinemaId))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should delete cinema and invoke save method only once")
    void test4B() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinemaDb();
        cinema.setDeleted(true);

        // WHEN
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
    @DisplayName("should delete cinema and return correct status")
    void test4C() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinemaDb();
        cinema.setDeleted(false);

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        try {
            cinemaService.deleteById(cinemaId);
        } catch (NotFoundCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(cinema.isDeleted(), "cinema has not been deleted");
    }


    @Test
    @DisplayName("should return correct number of elements on page in city")
    void test5A() {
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
    @DisplayName("should return incorrect number of elements on page in city")
    void test5B() {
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
    @DisplayName("should return not empty cinema collection in city")
    void test6A() {
        // GIVEN
        var city = "mockedCity";
        var resultSet = new HashSet<>(getCinemaList());

        when(cinemaRepository.findByAddress_CityAndDeleted(eq(city), eq(false)))
                .thenReturn(resultSet);

        // WHEN
        var resultService = cinemaService.findByCity(city);

        // THEN
        Assertions.assertNotNull(resultService, "result set of cinemas should not be null");
    }

    @Test
    @DisplayName("should return empty cinema collection in city")
    void test6B() {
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
    @DisplayName("should return not empty cinema collection")
    void test7A() {
        // GIVEN
        var resultSet = new HashSet<>(getCinemaList());

        // WHEN
        when(cinemaRepository.findByAndDeleted(eq(false)))
                .thenReturn(resultSet);

        var resultService = cinemaService.getAllCinemas();

        // THEN
        Assertions.assertNotNull(resultService, "Result cinema collection should not be null");
    }

    @Test
    @DisplayName("should return empty cinema collection")
    void test7B() {
        // GIVEN
        var resultSet = Collections.<Cinema>emptySet();

        // WHEN
        when(cinemaRepository.findByAndDeleted(eq(false)))
                .thenReturn(resultSet);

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
