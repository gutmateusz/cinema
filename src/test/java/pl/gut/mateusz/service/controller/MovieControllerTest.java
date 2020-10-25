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
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.repository.MovieRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should throw exception when does not exist")
    public void test1() throws Exception {/* import ze springtest*/
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().is(404))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error.msg").exists())
                .andExpect(jsonPath("$.error.msg").value("Movie does not exist in database"))
                .andExpect(jsonPath("$.error.apiErrorCode").value("API_ERROR_CODE_00001"));
    }

    @Test
    @DisplayName("should return movie")
    public void test2() throws Exception {
        Movie movie = movieRepository.save(Movie.builder().title("title").build());


        mockMvc.perform(get("/api/movies/" + movie.getId()))
                .andExpect(status().is(200))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").exists())
                .andExpect(jsonPath("$.content.id").value(movie.getId()));
    }

    @Test
    @DisplayName("should return saved movie")
    public void test3() throws Exception {
        mockMvc.perform(post("/api/movies/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()
                        .title("title")
                        .price(new BigDecimal("1"))
                        .description("description")
                        .movieUrl("www.movie.com")
                        .posterUrl("www.movie-post.co")
                        .genre(Genre.ACTION)
                        .releaseDate(LocalDate.now())
                        .duration(90)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return updated movie")
    public void test4() throws Exception {
        Movie movie = movieRepository.save(Movie.builder().title("title").build());

        mockMvc.perform(put("/api/movies/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()
                        .id(movie.getId())
                        .title("title")
                        .price(new BigDecimal("1"))
                        .description("description")
                        .movieUrl("www.movie.com")
                        .posterUrl("www.movie-post.co")
                        .genre(Genre.ACTION)
                        .releaseDate(LocalDate.now())
                        .duration(90)
                        .build())))
                .andExpect(status().is(200));
    }
}
