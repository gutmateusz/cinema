package pl.gut.mateusz.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.TestUtils;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class CinemaHallControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private CinemaHallRepository cinemaHallRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should add cinema hall for cinema")
    void test1A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        mockMvc.perform(post("/api/cinema-halls/cinemas/" + cinema.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN)
                .content(objectMapper.writeValueAsBytes(getCinemaHallDb())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception cinema does not exist in add method")
    void test1B() throws Exception {
        mockMvc.perform(post("/api/cinema-halls/cinemas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN)
                .content(objectMapper.writeValueAsBytes(getCinemaHallDb())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should update cinema hall for cinema")
    void test2A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        CinemaHall cinemaHall = getCinemaHall();
        cinemaHallRepository.save(cinemaHall);
        cinemaHall.setCinema(cinema);
        cinemaHallRepository.save(cinemaHall);

        mockMvc.perform(put("/api/cinema-halls/" + cinemaHall.getId() + "/cinemas/" + cinema.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN)
                .content(objectMapper.writeValueAsBytes(getCinemaHallDb())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if cinema hall does not exist in update method")
    void test2B() throws Exception {
        mockMvc.perform(put("/api/cinema-halls/1/cinemas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN)
                .content(objectMapper.writeValueAsBytes(getCinemaHallDb())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return cinema hall by id")
    void test3A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        CinemaHall cinemaHall = getCinemaHall();
        cinemaHallRepository.save(cinemaHall);
        cinemaHall.setCinema(cinema);
        cinemaHallRepository.save(cinemaHall);

        mockMvc.perform(get("/api/cinema-halls/" + cinemaHall.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN)
                .content(objectMapper.writeValueAsBytes(getCinemaHallDb())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if cinema hall does not exist by id")
    void test3B() throws Exception {
        mockMvc.perform(get("/api/cinema-halls/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN)
                .content(objectMapper.writeValueAsBytes(getCinemaHallDb())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete cinema hall")
    void test4A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        CinemaHall cinemaHall = getCinemaHall();
        cinemaHallRepository.save(cinemaHall);
        cinemaHall.setCinema(cinema);
        cinemaHallRepository.save(cinemaHall);

        mockMvc.perform(delete("/api/cinema-halls/" + cinemaHall.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if cinema hall does not exist in delete method")
    void test4B() throws Exception {
        mockMvc.perform(delete("/api/cinema-halls/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return set of cinema hall by cinema id")
    void test5A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Set<CinemaHall> cinemaHalls = getCinemaHallSet();
        cinemaHallRepository.saveAll(cinemaHalls);
        cinemaHalls.stream().peek(cinemaHall -> {
            cinemaHall.setCinema(cinema);
            cinemaHallRepository.save(cinemaHall);
        });

        mockMvc.perform(get("/api/cinema-halls/cinemas/" + cinema.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", TestUtils.JWT_ADMIN))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should return page of cinema hall by cinema")
    void test5B() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Set<CinemaHall> cinemaHalls = getCinemaHallSet();
        cinemaHallRepository.saveAll(cinemaHalls);
        cinemaHalls.stream().peek(cinemaHall -> {
            cinemaHall.setCinema(cinema);
            cinemaHallRepository.save(cinemaHall);
        });

        mockMvc.perform(get("/api/cinema-halls/page/cinemas/" + cinema.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .param("page", "0")
                .param("size", "10")
                .header("Authorization", TestUtils.JWT_ADMIN))
                .andExpect(status().is(200));
    }

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .name("mockedCinemaHall1")
                .width(20)
                .height(20)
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
