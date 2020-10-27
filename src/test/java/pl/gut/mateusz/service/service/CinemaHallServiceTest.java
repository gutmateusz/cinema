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
public class CinemaHallServiceTest {

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private CinemaHallServiceImpl cinemaHallService;


    @Test
    @DisplayName("should throw exception if Cinema does not exist")
    public void test1() {
        // GIVEN
        var cinemaId = 1L;
        var cinemaHall = getCinemaHall();

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        //WHEN THEN

        assertThatThrownBy(() -> cinemaHallService.add(cinemaId, cinemaHall))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should add cinemaHall to db")
    public void test1a() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        cinema.setId(cinemaId);
        var cinemaHall = getCinemaHall();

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
    @DisplayName("should throw exception if cinemaHall already exists in db")
    public void test1b() {
        // GIVEN
        var cinemaId = 1L;
        var cinema = getCinema();
        cinema.setId(cinemaId);
        var cinemaHall = getCinemaHall();
        cinemaHall.setDeleted(false);

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(cinemaHallRepository.findByNameAndWidthAndHeightAndCinema_Id(
                cinemaHall.getName(), cinemaHall.getWidth(), cinemaHall.getHeight(), cinemaId
        )).thenReturn(Optional.of(cinemaHall));

        assertThatThrownBy(() -> cinemaHallService.add(cinemaId, cinemaHall))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should throw exception if CinemaHall does not exist in database")
    public void test2() {
        // GIVEN
        var id = 1L;

        when(cinemaHallRepository.findByIdAndDeleted(eq(id), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> cinemaHallService.getById(id))
                .isInstanceOf(NotFoundCinemaHallException.class);
    }

    @Test
    @DisplayName("should return correct CinemaHall")
    public void test2b() {
        // GIVEN
        var id = 1L;
        var cinemaHall = getCinemaHall();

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
        Assertions.assertEquals(cinemaHall, cinemaHallReturn, "No CinemaHall with id");
    }


    @Test
    @DisplayName("should throw exception if the new CinemaHall exists in database")
    public void test3() {
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaHallId = 1L;
        var cinemaHallDb = getCinemaHallDb();
        var cinemaHall = getCinemaHall();

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));
        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHallId), eq(false)))
                .thenReturn(Optional.of(cinemaHallDb));
        when(cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(
                        cinemaHall.getName(), cinemaHall.getWidth(), cinemaHall.getHeight(), cinemaId
                )).thenReturn(Optional.of(cinemaHall));


        assertThatThrownBy(() -> cinemaHallService.update(cinemaId, cinemaHallId, cinemaHall))
                .isInstanceOf(NotValidCinemaHallException.class);
    }


    @Test
    @DisplayName("should invoke update method")
    public void test3b() {
        var cinemaId = 1L;
        var cinema = getCinema();
        var cinemaHallId = 1L;
        var cinemaHallDb = getCinemaHallDb();
        var cinemaHallToUpdate = getCinemaHall();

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
        Assertions.assertTrue(executed[0], "CinemaHall has not been updated");
    }


    @Test
    @DisplayName("should delete CinemaHall by id")
    public void test3c() {
        var cinemaHallId = 1L;
        var cinemaHall = getCinemaHall();
        cinemaHall.setDeleted(true);

        when(cinemaHallRepository.findByIdAndDeleted(eq(cinemaHallId), eq(false)))
                .thenReturn(Optional.of(cinemaHall));

        try {
            cinemaHallService.deleteCinemaHallFromCinema(cinemaHallId);
        } catch (NotFoundCinemaHallException e) {
            fail("Unexpected error", e);
        }

        Assertions.assertTrue(cinemaHall.isDeleted(), "");
    }

    @Test
    @DisplayName("should return set ofCinemaHalls by cinemaId")
    public void test4() {
        var cinemaId = 1L;
        var cinemaHalls = getCinemaHallSet();

        when(cinemaHallRepository.findByDeletedAndCinema_Id(eq(false), eq(cinemaId)))
                .thenReturn(cinemaHalls);

        Set<CinemaHall> resultSet;

        resultSet = cinemaHallService.getByCinemaId(cinemaId);

        Assertions.assertEquals(cinemaHalls, resultSet);
    }


    @Test
    @DisplayName("should return empty set ofCinemaHalls by cinemaId")
    public void test4a() {
        var cinemaId = 1L;
        var cinemaHalls = Collections.<CinemaHall>emptySet();

        when(cinemaHallRepository.findByDeletedAndCinema_Id(eq(false), eq(cinemaId)))
                .thenReturn(cinemaHalls);

        Set<CinemaHall> resultSet;

        resultSet = cinemaHallService.getByCinemaId(cinemaId);

        Assert.isTrue(resultSet.isEmpty());
    }

    @Test
    @DisplayName("should return page of the CinemaHall by cinemaId")
    public void test5() {
        var cinemaId = 1L;
        List<CinemaHall> cinemaHallList = new ArrayList<>(getCinemaHallSet());

        Page<CinemaHall> foundPage = new PageImpl<>(cinemaHallList);
        when(cinemaHallRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        Pageable pageable = PageRequest.of(1, 10);
        Page<CinemaHall> foundResult = cinemaHallService.getPageCinemaHallByCinemaId(cinemaId, pageable);

        Assertions.assertEquals(3, foundResult.getSize());
    }

    @Test
    @DisplayName("should return empty page of the CinemaHall by cinemaId")
    public void test5a() {
        var cinemaId = 1L;
        List<CinemaHall> cinemaHallList = Collections.emptyList();

        Page<CinemaHall> foundPage = new PageImpl<>(cinemaHallList);
        when(cinemaHallRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        Pageable pageable = PageRequest.of(1, 10);
        Page<CinemaHall> foundResult = cinemaHallService.getPageCinemaHallByCinemaId(cinemaId, pageable);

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
