package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidAddressException;
import pl.gut.mateusz.exception.NotValidCinemaException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.impl.CinemaServiceImpl;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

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
        Assertions.assertTrue(executed[0], "Address has not been saved");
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
}
