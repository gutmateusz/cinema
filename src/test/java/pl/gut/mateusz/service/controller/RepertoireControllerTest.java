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
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.CinemaHallDto;
import pl.gut.mateusz.domain.dto.RepertoireDto;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.TestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class RepertoireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepertoireRepository repertoireRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CinemaHallRepository cinemaHallRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should add repertoire")
    void test1A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        CinemaHallDto cinemaHallDto = getCinemaHallDto(cinemaHall.getId());
        RepertoireDto repertoireDto = getRepertoireDto(movie.getId(), cinemaHallDto);

        mockMvc.perform(post("/api/repertoires")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(repertoireDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if movie does not exist in method add")
    void test1B() throws Exception {
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        CinemaHallDto cinemaHallDto = getCinemaHallDto(cinemaHall.getId());
        RepertoireDto repertoireDto = getRepertoireDto(2L, cinemaHallDto);

        mockMvc.perform(post("/api/repertoires")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(repertoireDto)))
                .andExpect(status().is(404));
    }


    @Test
    @DisplayName("should update repertoire")
    void test2A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire());
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);
        repertoireRepository.save(repertoire);

        Movie movieToUpdate = movieRepository.save(getMovieUpdate());


        CinemaHallDto cinemaHallDto = getCinemaHallDto(cinemaHall.getId());
        RepertoireDto repertoireDto = getRepertoireDto(movieToUpdate.getId(), cinemaHallDto);

        mockMvc.perform(put("/api/repertoires/" + repertoire.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(repertoireDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if repertoire does not exist in method update")
    void test2B() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire());
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);
        repertoireRepository.save(repertoire);

        CinemaHallDto cinemaHallDto = getCinemaHallDto(cinemaHall.getId());
        RepertoireDto repertoireDto = getRepertoireDto(2L, cinemaHallDto);

        mockMvc.perform(put("/api/repertoires/" + repertoire.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(repertoireDto)))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return repertoire by method get")
    void test3A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire());
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);
        repertoireRepository.save(repertoire);

        mockMvc.perform(get("/api/repertoires/" + repertoire.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception repertoire does not exist in method get")
    void test3B() throws Exception {
        mockMvc.perform(get("/api/repertoires/2")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete repertoire")
    void test4A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire());
        repertoire.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);
        repertoireRepository.save(repertoire);

        mockMvc.perform(delete("/api/repertoires/" + repertoire.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if repertoire does not exist in method delete")
    void test4B() throws Exception {
        mockMvc.perform(delete("/api/repertoires/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return repertoire page")
    void test5A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Set<Repertoire> repertoireSet = getRepertoireSet();
        repertoireRepository.saveAll(repertoireSet);

        repertoireSet.stream().peek(repertoire -> {
            repertoire.setMovie(movie);
            repertoire.setCinemaHall(cinemaHall);
            repertoireRepository.save(repertoire);
        });

        mockMvc.perform(get("/api/repertoires/date")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .param("dateFrom", LocalDate.now().minusDays(10).toString())
                .param("dateTo", LocalDate.now().plusDays(10).toString())
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return repertoire page by movie")
    void test6A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Set<Repertoire> repertoireSet = getRepertoireSet();
        repertoireRepository.saveAll(repertoireSet);

        repertoireSet.stream().peek(repertoire -> {
            repertoire.setMovie(movie);
            repertoire.setCinemaHall(cinemaHall);
            repertoireRepository.save(repertoire);
        });

        mockMvc.perform(get("/api/repertoires")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .param("movieId", movie.getId().toString())
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return repertoire set by movie")
    void test7A() throws Exception {
        Movie movie = movieRepository.save(getMovie());
        Set<Repertoire> repertoireSet = getRepertoireSet();
        repertoireRepository.saveAll(repertoireSet);

        repertoireSet.forEach(repertoire -> {
            repertoire.setMovie(movie);
            repertoireRepository.save(repertoire);
        });

        mockMvc.perform(get("/api/repertoires/movies/" + movie.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .param("dateStart",LocalDate.now().toString()))
                .andExpect(status().is(200));
    }

    private Movie getMovie() {
        return Movie.builder()
                .title("title")
                .price(new BigDecimal("50"))
                .description("description")
                .movieUrl("https://www.youtube.com/watch?v=mocked1")
                .posterUrl("www.movie-post.com")
                .genre(Genre.ACTION)
                .releaseDate(LocalDate.now().minusYears(1))
                .duration(90)
                .build();
    }

    private Movie getMovieUpdate() {
        return Movie.builder()
                .title("title2")
                .price(new BigDecimal("30"))
                .description("description2")
                .movieUrl("https://www.youtube.com/watch?v=mocked1")
                .posterUrl("www.movie-post2.com")
                .genre(Genre.SCIENCE_FICTION)
                .releaseDate(LocalDate.now().minusYears(10))
                .duration(90)
                .build();
    }

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .name("mockedCinemaHall")
                .height(5)
                .height(5)
                .build();
    }

    private CinemaHallDto getCinemaHallDto(Long cinemaHallId) {
        return CinemaHallDto.builder()
                .id(cinemaHallId)
                .name("mockedCinemaHall")
                .width(10)
                .height(10)
                .build();
    }


    private RepertoireDto getRepertoireDto(Long movieId, CinemaHallDto cinemaHallDto) {
        return RepertoireDto.builder()
                .dateTimeStart(LocalDateTime.now().plusDays(1).toString())
                .movieId(movieId)
                .cinemaHallDto(cinemaHallDto)
                .build();
    }

    private Repertoire getRepertoire() {
        return Repertoire.builder()
                .dataTimeStart(LocalDateTime.now().minusDays(1))
                .build();
    }

    private Set<Repertoire> getRepertoireSet() {
        return Set.of(
                Repertoire.builder().dataTimeStart(LocalDateTime.now().plusDays(1)).build(),
                Repertoire.builder().dataTimeStart(LocalDateTime.now().plusDays(2)).build(),
                Repertoire.builder().dataTimeStart(LocalDateTime.now().plusDays(3)).build(),
                Repertoire.builder().dataTimeStart(LocalDateTime.now().plusDays(4)).build()
        );
    }
}
