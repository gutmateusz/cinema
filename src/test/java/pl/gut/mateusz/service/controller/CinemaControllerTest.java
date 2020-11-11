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
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.TestUtils;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class CinemaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CinemaRepository cinemaRepository;


    @Test
    @DisplayName("should return  saved Cinema")
    public void test1A() throws Exception {
        mockMvc.perform(post("/api/cinemas")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getCinemaDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema already exists in database with save method")
    public void test1B() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());

        mockMvc.perform(post("/api/cinemas")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getCinemaDto())))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should return  updated Cinema")
    public void test2A() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());
        mockMvc.perform(put("/api/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Cinema.builder()
                        .name("mockedNameChange")
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema does not exists with update method")
    public void test2B() throws Exception {
        mockMvc.perform(put("/api/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Cinema.builder()
                        .name("mockedNameChange")
                        .build())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return Cinema by id")
    public void test3A() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());

        mockMvc.perform(get("/api/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema does not exist in get method")
    public void test3B() throws Exception {

        mockMvc.perform(get("/api/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete Cinema by id")
    public void test4A() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());

        mockMvc.perform(delete("/api/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema does not exist with delete method")
    public void test4B() throws Exception {

        mockMvc.perform(delete("/api/cinemas/1" )
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test   // zwraca page
    @DisplayName("should return Cinema page by city")
    public void test5A() throws Exception {

        mockMvc.perform(get("/api/cinemas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Cinema.builder()
                        .name("mockedName")
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return Cinema set by city")
    public void test6A() throws Exception {
        var cinemaId = 1L;
        mockMvc.perform(get("/api/cities/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Cinema.builder()
                        .name("mockedName")
                        .build())))
                .andExpect(status().is(200));
    }

    @Test   // zwraca seta, w patchu miasto
    @DisplayName("should return all Cinemas")
    public void test7A() throws Exception {
        mockMvc.perform(get("/api/all")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Cinema.builder()
                        .name("mockedName")
                        .build())))
                .andExpect(status().is(200));
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .name("CinemaMock")
                .build();
    }

    private CinemaDto getCinemaDto() {
        return CinemaDto.builder()
                .name("CinemaMockDb")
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
