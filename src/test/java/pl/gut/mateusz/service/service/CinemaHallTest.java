package pl.gut.mateusz.service.service;

import io.jsonwebtoken.lang.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.impl.CinemaHallServiceImpl;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CinemaHallTest {

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private CinemaHallServiceImpl cinemaHallService;


    @Test
    @DisplayName("should throw exception if cinema for cinema hall does not exist")
    void test1A() {
        // GIVEN
        var cinemaId = 1L;
        var cinemaHall = getCinemaHall();

        //WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> cinemaHallService.add(cinemaId, cinemaHall))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should add cinema hall and execute method")
    void test1B() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        cinema.setId(cinemaId);
        var cinemaHall = getCinemaHall();

        //WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(cinemaHallRepository.findByNameAndWidthAndHeightAndCinema_Id(
                cinemaHall.getName(), cinemaHall.getWidth(), cinemaHall.getHeight(), cinemaId
        )).thenReturn(Optional.empty());

        cinemaHall.setCinema(cinema);

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            CinemaHall cinemaHallArg = invocation.getArgument(0);
            cinemaHallArg.setId(1L);

            executed[0] = true;
            return cinemaHallArg;
        }).when(cinemaHallRepository).save(any());

        try {
            cinemaHallService.add(cinemaId, cinemaHall);
        } catch (NotValidCinemaHallException | NotFoundCinemaException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "CinemaHall has not been saved");
    }

    @Test
    @DisplayName("should throw exception if cinema hall already exists")
    void test1C() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        cinema.setId(cinemaId);
        var cinemaHall = getCinemaHall();
        cinemaHall.setDeleted(false);

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(cinemaHallRepository.findByNameAndWidthAndHeightAndCinema_Id(
                cinemaHall.getName(), cinemaHall.getWidth(), cinemaHall.getHeight(), cinemaId
        )).thenReturn(Optional.of(cinemaHall));

        // THEN
        assertThatThrownBy(() -> cinemaHallService.add(cinemaId, cinemaHall))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should throw exception if cinema hall does not exist")
    void test2A() {
        // GIVEN
        var id = 1L;

        // WHEN
        when(cinemaHallRepository.findByIdAndDeleted(eq(id), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> cinemaHallService.getById(id))
                .isInstanceOf(NotFoundCinemaHallException.class);
    }

    @Test
    @DisplayName("should return correct cinema hall")
    void test2B() {
        // GIVEN
        var id = 1L;
        var cinemaHall = getCinemaHall();

        // WHEN
        when(cinemaHallRepository.findByIdAndDeleted(eq(id), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        CinemaHall cinemaHallReturn;
        try {
            cinemaHallReturn = cinemaHallService.getById(id);
        } catch (NotFoundCinemaHallException e) {
            fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(cinemaHall, cinemaHallReturn, "No cinema hall with id");
    }


    @Test
    @DisplayName("should throw exception if the cinema hall already exists")
    void test3A() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaHallId = 1L;
        var cinemaHallDb = getCinemaHallDb();
        var cinemaHall = getCinemaHall();

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));
        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHallId), eq(false)))
                .thenReturn(Optional.of(cinemaHallDb));
        when(cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(
                        cinemaHall.getName(), cinemaHall.getWidth(), cinemaHall.getHeight(), cinemaId
                )).thenReturn(Optional.of(cinemaHall));

        // THEN
        assertThatThrownBy(() -> cinemaHallService.update(cinemaId, cinemaHallId, cinemaHall))
                .isInstanceOf(NotValidCinemaHallException.class);
    }


    @Test
    @DisplayName("should cinema hall and invoke save method only once")
    void test3B() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaHallId = 1L;
        var cinemaHallDb = getCinemaHallDb();
        var cinemaHallToUpdate = getCinemaHall();

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));
        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHallId), eq(false)))
                .thenReturn(Optional.of(cinemaHallDb));
        when(cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(
                        cinemaHallToUpdate.getName(), cinemaHallToUpdate.getWidth(), cinemaHallToUpdate.getHeight(), cinemaId
                )).thenReturn(Optional.empty());

        cinemaHallDb.setCinema(cinema);
        cinemaHallDb.setHeight(cinemaHallToUpdate.getHeight());
        cinemaHallDb.setWidth(cinemaHallToUpdate.getWidth());
        cinemaHallDb.setName(cinemaHallToUpdate.getName());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            CinemaHall cinemaHallArg = invocation.getArgument(0);
            executed[0] = true;
            return cinemaHallArg;
        }).when(cinemaHallRepository).save(any());

        try {
            cinemaHallService.update(cinemaId, cinemaHallId, cinemaHallToUpdate);
        } catch (NotValidCinemaHallException | NotFoundCinemaHallException | NotFoundCinemaException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "cinema hall has not been updated");
    }


    @Test
    @DisplayName("should delete cinema hall")
    void test4A() {
        // GIVEN
        var cinemaHallId = 1L;
        var cinemaHall = getCinemaHall();
        cinemaHall.setDeleted(true);

        // WHEN
        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHallId), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        try {
            cinemaHallService.deleteCinemaHall(cinemaHallId);
        } catch (NotFoundCinemaHallException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(cinemaHall.isDeleted(), "cinema hall should not exist");
    }

    @Test
    @DisplayName("should return cinema halls for cinema")
    void test5A() {
        // GIVEN
        var cinemaId = 1L;
        var cinemaHalls = getCinemaHallSet();

        // WHEN
        when(cinemaHallRepository.findByDeletedAndCinema_Id(eq(false), eq(cinemaId)))
                .thenReturn(cinemaHalls);

        Set<CinemaHall> resultSet;

        resultSet = cinemaHallService.getByCinemaId(cinemaId);

        // THEN
        Assertions.assertEquals(cinemaHalls, resultSet);
    }


    @Test
    @DisplayName("should return no cinema halls for cinema")
    void test5B() {
        // GIVEN
        var cinemaId = 1L;
        var cinemaHalls = Collections.<CinemaHall>emptySet();

        // WHEN
        when(cinemaHallRepository.findByDeletedAndCinema_Id(eq(false), eq(cinemaId)))
                .thenReturn(cinemaHalls);

        Set<CinemaHall> resultSet = cinemaHallService.getByCinemaId(cinemaId);

        // THEN
        Assert.isTrue(resultSet.isEmpty());
    }

    @Test
    @DisplayName("should return correct number of elements in page of cinema hall from cinema")
    void test6A() {
        // GIVEN
        var cinemaId = 1L;
        List<CinemaHall> cinemaHallList = new ArrayList<>(getCinemaHallSet());
        Page<CinemaHall> foundPage = new PageImpl<>(cinemaHallList);

        // WHEN
        when(cinemaHallRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        Pageable pageable = PageRequest.of(1, 10);
        Page<CinemaHall> foundResult = cinemaHallService.getPageCinemaHallByCinemaId(cinemaId, pageable);

        // THEN
        Assertions.assertEquals(3, foundResult.getSize());
    }

    @Test
    @DisplayName("should return incorrect number of elements in page of cinema hall from cinema")
    void test6B() {
        // GIVEN
        var cinemaId = 1L;
        List<CinemaHall> cinemaHallList = Collections.emptyList();
        Page<CinemaHall> foundPage = new PageImpl<>(cinemaHallList);

        // WHEN
        when(cinemaHallRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        Pageable pageable = PageRequest.of(1, 10);
        Page<CinemaHall> foundResult = cinemaHallService.getPageCinemaHallByCinemaId(cinemaId, pageable);

        // THEN
        Assertions.assertNotEquals(3, foundResult.getSize());
    }

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .name("mockedCinemaHall")
                .width(10)
                .height(10)
                .build();
    }

    private CinemaHall getCinemaHallDb() {
        return CinemaHall.builder()
                .id(1L)
                .name("mockedCinemaHall")
                .width(10)
                .height(10)
                .build();
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .name("mockedCinema")
                .build();
    }

    private Set<CinemaHall> getCinemaHallSet() {
        return Set.of(
                CinemaHall.builder()
                        .name("mockedCinemaHall1")
                        .width(10)
                        .height(10)
                        .build(),

                CinemaHall.builder()
                        .name("mockedCinemaHall2")
                        .width(20)
                        .height(20)
                        .build(),

                CinemaHall.builder()
                        .name("mockedCinemaHall3")
                        .width(30)
                        .height(30)
                        .build()
        );
    }
}
