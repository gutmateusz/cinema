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
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.TestUtils;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class StatisticsControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private CinemaHallRepository cinemaHallRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should return profitable Customers")
    void test1A() throws Exception {

        mockMvc.perform(get("/api/profitable/customers")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable Genres")
    void test2A() throws Exception {
        mockMvc.perform(post("/api/profitable/genres")
                .contentType(MediaType.APPLICATION_JSON)
        )
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable Movies")
    void test3A() throws Exception {
        mockMvc.perform(post("/api/profitable/movies")
                .contentType(MediaType.APPLICATION_JSON)

        )
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable Months")
    void test4A() throws Exception {
        mockMvc.perform(post("/api/profitable/months")
                .contentType(MediaType.APPLICATION_JSON)
        )
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable dates of Movie")
    void test5A() throws Exception {
        mockMvc.perform(post("/api/profitable/premiers")
                .contentType(MediaType.APPLICATION_JSON)
        )
                .andExpect(status().is(200));
    }

    private List<Customer> getCustomers() {
        return List.of(
                Customer.builder().id(1L).build(),
                Customer.builder().id(2L).build(),
                Customer.builder().id(3L).build(),
                Customer.builder().id(4L).build()
        );
    }

    private Customer getCustomer() {
        return Customer.builder().build();
    }

    private List<Movie> getMovieList() {
        return List.of(
                Movie.builder().id(1L).releaseDate(LocalDate.now().minusMonths(12)).build(),
                Movie.builder().id(2L).releaseDate(LocalDate.now().minusMonths(11)).build(),
                Movie.builder().id(3L).releaseDate(LocalDate.now().minusMonths(10)).build(),
                Movie.builder().id(4L).releaseDate(LocalDate.now().minusMonths(9)).build()
        );
    }

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .name("mockedCinemaHall")
                .height(5)
                .height(5)
                .build();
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

    private Repertoire getRepertoire() {
        return Repertoire.builder()
                .dataTimeStart(LocalDateTime.now().minusDays(1))
                .build();
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .name("CinemaMock")
                .build();
    }
}
