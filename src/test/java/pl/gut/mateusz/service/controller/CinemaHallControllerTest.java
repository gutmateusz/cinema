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

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class CinemaHallControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private CinemaHallRepository cinemaHallRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should return saved CinemaHall for Cinema")
    public void test1A() throws Exception {
        var cinemaId = 1L;

        mockMvc.perform(post("api/cinema-halls/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in save CinemaHall for Cinema")
    public void test1B() throws Exception {
        var cinemaId = 1L;

        mockMvc.perform(post("api/cinema-halls/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception no 2 ??? in save CinemaHall for Cinema")
    public void test1C() throws Exception {
        var cinemaId = 1L;

        mockMvc.perform(post("api/cinema-halls/cinema/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should update CinemaHall for Cinema")
    public void test2A() throws Exception {
        var cinemaHallId = 1L;
        var cinemaId = 1L;

        mockMvc.perform(put("api/cinema-halls/ " + cinemaHallId + "/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception method update CinemaHall for Cinema")
    public void test2B() throws Exception {
        var cinemaHallId = 1L;
        var cinemaId = 1L;

        mockMvc.perform(put("api/cinema-halls/ " + cinemaHallId + "/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return CinemaHall by id")
    public void test3A() throws Exception {
        var cinemaHallId = 1L;

        mockMvc.perform(get("api/cinema-halls/ " + cinemaHallId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return CinemaHall by id")
    public void test3B() throws Exception {
        var cinemaHallId = 1L;

        mockMvc.perform(get("api/cinema-halls/ " + cinemaHallId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        .name("mockedName")
                        .width(10)
                        .height(10)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should delete by id")
    public void test4A() throws Exception {
        var cinemaHallId = 1L;

        mockMvc.perform(get("api/cinema-halls/ " + cinemaHallId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                     // czy boolean ??
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should should throw exception in delete CinemaHall by id")
    public void test4B() throws Exception {
        var cinemaHallId = 1L;

        mockMvc.perform(get("api/cinema-halls/ " + cinemaHallId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        // exception ??
                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should return set of CinemaHalls  by cinemaId")
    public void test5A() throws Exception {
        var cinemaId = 1L;

        mockMvc.perform(get("api/cinema-halls/cinemas/ " + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        // exception ??
                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should return page of CinemaHalls  by cinemaId")
    public void test5B() throws Exception {
        var cinemaId = 1L;

        mockMvc.perform(put("api/cinema-halls/page/cinemas/ " + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(CinemaHall.builder()
                        // exception ??
                        .build())))
                .andExpect(status().is(200));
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
