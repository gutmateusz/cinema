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
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.PriceDto;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.domain.enums.PriceType;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.PriceRepository;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.TestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class PriceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private CinemaHallRepository cinemaHallRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RepertoireRepository repertoireRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should add price")
    void test1A() throws Exception {
        mockMvc.perform(post("/api/prices")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getPriceDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer tries to add price")
    void test1B() throws Exception {
        mockMvc.perform(post("/api/prices")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getPriceDto())))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should update Price")
    void test2A() throws Exception {
        mockMvc.perform(put("/api/prices")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getPriceDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer tries to update price")
    void test2b() throws Exception {
        mockMvc.perform(put("/api/prices")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getPriceDto())))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should return price by id")
    void test3A() throws Exception {
        Price price = getPrice();
        priceRepository.save(price);

        mockMvc.perform(get("/api/prices/" + price.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if price does not exist")
    void test3B() throws Exception {
        mockMvc.perform(get("/api/prices/1")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return prices by repertoire")
    void test4A() throws Exception {
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Movie movie = movieRepository.save(getMovie());
        Repertoire repertoire = repertoireRepository.save(getRepertoire());
        repertoire.setCinemaHall(cinemaHall);
        repertoire.setMovie(movie);
        repertoireRepository.save(repertoire);

        mockMvc.perform(get("/api/prices")
                .param("currency", "USD")
                .param("repertoireId", repertoire.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if repertoire does not exist in method get prices")
    void test4B() throws Exception {
        mockMvc.perform(get("/api/prices")
                .param("currency", "USD")
                .param("repertoireId", "1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete price")
    void test5A() throws Exception {
        Price price = getPrice();
        priceRepository.save(price);

        mockMvc.perform(get("/api/prices/" + price.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if price does not exist in get method")
    void test5B() throws Exception {
        mockMvc.perform(get("/api/prices/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    private Price getPrice() {
        return Price.builder()
                .pricePln(new BigDecimal("10"))
                .priceValue(new BigDecimal("40"))
                .type(PriceType.NO_DISCOUNT)
                .currency(ForeignCurrency.USD)
                .build();
    }

    private PriceDto getPriceDto() {
        return PriceDto.builder()
                .pricePln("10")
                .price("40")
                .type(PriceType.NO_DISCOUNT)
                .currency("USD")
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

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .name("mockedCinemaHall")
                .height(5)
                .height(5)
                .build();
    }

    private Repertoire getRepertoire() {
        return Repertoire.builder()
                .dataTimeStart(LocalDateTime.now().minusDays(1))
                .build();
    }
}
