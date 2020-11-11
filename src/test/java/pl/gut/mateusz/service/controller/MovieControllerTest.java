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
import pl.gut.mateusz.service.TestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test  //todo: czy dodajemy @BeforeEach na obiekcie ?
    @DisplayName("should return saved movie")
    void test1A() throws Exception {
        mockMvc.perform(post("/api/movies")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getMovie())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should throw exception if Seller tries to add Movie")
    void test1B() throws Exception {
        mockMvc.perform(post("/api/movies")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getMovie())))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should return updated movie")
    void test2A() throws Exception {
        Movie movie = movieRepository.save(getMovie());

        mockMvc.perform(put("/api/movies/" + movie.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()
                        .id(movie.getId())
                        .title("title")
                        .price(new BigDecimal("10"))
                        .description("description")
                        .movieUrl("https://www.youtube.com/watch?v=newMockedLink")
                        .posterUrl("www.mockedPostUrl.com")
                        .genre(Genre.ACTION)
                        .releaseDate(LocalDate.now())
                        .duration(90)
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception Movie does not exist in updated movie")
    void test2B() throws Exception {
        mockMvc.perform(put("/api/movies/2")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()
                        .title("title")
                        .price(new BigDecimal("1"))
                        .description("description")
                        .movieUrl("https://www.youtube.com/watch?v=mocked")
                        .posterUrl("www.movie-post.com")
                        .genre(Genre.ACTION)
                        .releaseDate(LocalDate.now())
                        .duration(90)
                        .build())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should throw exception when movie does not exist")
    void test3A() throws Exception {
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().is(404))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error.msg").exists())
                .andExpect(jsonPath("$.error.msg").value("Movie does not exist in database"))
                .andExpect(jsonPath("$.error.apiErrorCode").value("API_ERROR_CODE_00001"));
    }

    @Test
    @DisplayName("should return Movie with get method")
    void test3B() throws Exception {
        Movie movie = movieRepository.save(getMovie());

        mockMvc.perform(get("/api/movies/" + movie.getId()))
                .andExpect(status().is(200))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").exists())
                .andExpect(jsonPath("$.content.id").value(movie.getId()));
    }

    @Test
    @DisplayName("should delete movie")
    void test4A() throws Exception {
        Movie movie = movieRepository.save(getMovie());

        mockMvc.perform(delete("/api/movies/" + movie.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in delete movie")
    void test4B() throws Exception {
        mockMvc.perform(delete("/api/movies/3")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return movie page")
    void test5A() throws Exception {
        mockMvc.perform(get("/api/movies/")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return all movies")
    void test6A() throws Exception {
        mockMvc.perform(get("/api/movies/all")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return movies by autocomplete")
    void test7A() throws Exception {
        Movie movie = movieRepository.save(Movie.builder().id(1L).title("title").build());


        mockMvc.perform(get("/api/movies/autocomplete")
                .contentType(MediaType.APPLICATION_JSON)
                .param("title", movie.getTitle()))
                .andExpect(status().is(200));
    }

    private Movie getMovie() {
        return Movie.builder()
                .title("title")
                .price(new BigDecimal("1"))
                .description("description")
                .movieUrl("https://www.youtube.com/watch?v=mocked")
                .posterUrl("www.movie-post.com")
                .genre(Genre.ACTION)
                .releaseDate(LocalDate.now().minusYears(1))
                .duration(90)
                .build();
    }

    private Set<Movie> getMovieSet() {
        return Set.of(
                Movie
                        .builder()
                        .id(1L)
                        .title("mockedTitle")
                        .description("mockedDescription")
                        .duration(90)
                        .price(new BigDecimal("40"))
                        .releaseDate(LocalDate.of(2000, 1, 1))
                        .movieUrl("m=www.mockedUrl1.com")
                        .posterUrl("www.mockedPOstUrl.com")
                        .genre(Genre.ACTION)
                        .build(),

                Movie
                        .builder()
                        .id(2L)
                        .title("mockedTitle2")
                        .description("mockedDescription")
                        .duration(60)
                        .price(new BigDecimal("50"))
                        .releaseDate(LocalDate.of(2000, 12, 1))
                        .movieUrl("www.m=mockedUrl2.com")
                        .posterUrl("www.mockedPOstUrl2.com")
                        .genre(Genre.THRILLER)
                        .build(),

                Movie
                        .builder()
                        .id(3L)
                        .title("mockedTitle3")
                        .description("mockedDescription3")
                        .duration(90)
                        .price(new BigDecimal("30"))
                        .releaseDate(LocalDate.of(2000, 11, 1))
                        .movieUrl("www.m=mockedUrl3.com")
                        .posterUrl("www.mockedPOstUrl3.com")
                        .genre(Genre.COMEDY)
                        .build());
    }
}
