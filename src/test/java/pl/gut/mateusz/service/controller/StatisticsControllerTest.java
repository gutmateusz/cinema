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
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.TicketRepository;

import java.time.LocalDate;
import java.util.List;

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
    private MovieRepository movieRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should return profitable Customers")
    void test1A() throws Exception {
        mockMvc.perform(post("/api/profitable/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable Genres")
    void test2A() throws Exception {
        mockMvc.perform(post("/api/profitable/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //zwraca interfejs
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable Movies")
    void test3A() throws Exception {
        mockMvc.perform(post("/api/profitable/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()
                        //zwraca interfejs
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable Months")
    void test4A() throws Exception {
        mockMvc.perform(post("/api/profitable/months")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()
                        //zwraca interfejs
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return profitable dates of Movie")
    void test5A() throws Exception {
        mockMvc.perform(post("/api/profitable/premiers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Movie.builder()

                        .build())))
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

    private List<Movie> getMovieList() {
        return List.of(
                Movie.builder().id(1L).releaseDate(LocalDate.now().minusMonths(12)).build(),
                Movie.builder().id(2L).releaseDate(LocalDate.now().minusMonths(11)).build(),
                Movie.builder().id(3L).releaseDate(LocalDate.now().minusMonths(10)).build(),
                Movie.builder().id(4L).releaseDate(LocalDate.now().minusMonths(9)).build()
        );
    }
}
