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
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.domain.enums.PriceType;
import pl.gut.mateusz.domain.enums.TicketStatus;
import pl.gut.mateusz.repository.*;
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
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CinemaHallRepository cinemaHallRepository;

    @Autowired
    private RepertoireRepository repertoireRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should but Ticket by internet ")
    void test1A() throws Exception {
        // GIVEN
        customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));

        TicketDto ticketDto = getTicketDto(price.getId(), null, repertoire.getId());


        // THEN
        mockMvc.perform(post("/api/tickets")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(ticketDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method buy by Internet")
    void test1B() throws Exception {
        // GIVEN
        TicketDto ticketDto = getTicketDto(3L, null, 3L);

        // THEN
        mockMvc.perform(post("/api/tickets")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(ticketDto)))
                .andExpect(status().is(404));
    }


    @Test
    @DisplayName("should buy Ticket on site")
    void test2A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        TicketDto ticketDto = getTicketDto(price.getId(), customer.getId(), repertoire.getId());

        // THEN
        mockMvc.perform(post("/api/tickets/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(ticketDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method buy by on site")
    void test2B() throws Exception {
        mockMvc.perform(post("/api/tickets/customers/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getTicketDto(1L, 1L, 1L))))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should throw exception if Customer tries buy in method buy by on site ")
    void test2C() throws Exception {
        mockMvc.perform(post("/api/tickets/customers/1")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getTicketDto(1L, 1L, 1L))))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should update Ticket")
    void test3A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        Ticket savedFirst = Ticket.builder().rowNo(2).columnNo(2).ticketStatus(TicketStatus.ORDERED).build();
        Ticket saveOperation = ticketRepository.save(savedFirst);
        saveOperation.setCustomer(customer);
        saveOperation.setRepertoire(repertoire);
        saveOperation.setPrice(price);
        ticketRepository.save(saveOperation);


        TicketDto ticketDto = getTicketDto(price.getId(), customer.getId(), repertoire.getId());
        ticketDto.setRowNo(3);
        ticketDto.setColumnNo(3);

        // THEN
        mockMvc.perform(put("/api/tickets/" + saveOperation.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(ticketDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method update Ticket")
    void test3B() throws Exception {
        TicketDto ticketDto = getTicketDto(1L, 1L, 1L);
        ticketDto.setColumnNo(4);
        ticketDto.setRowNo(4);
        mockMvc.perform(put("/api/tickets/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(ticketDto)))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return Ticket by getById method")
    void test4A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        Ticket savedFirst = Ticket.builder().rowNo(2).columnNo(2).ticketStatus(TicketStatus.ORDERED).build();
        Ticket saveOperation = ticketRepository.save(savedFirst);
        saveOperation.setCustomer(customer);
        saveOperation.setRepertoire(repertoire);
        saveOperation.setPrice(price);
        ticketRepository.save(saveOperation);

        // THEN
        mockMvc.perform(get("/api/tickets/" + savedFirst.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should exception by getById method")
    void test4B() throws Exception {
        mockMvc.perform(get("/api/tickets/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return page of Ticket by Customer id")
    void test5A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        Ticket savedFirst = Ticket.builder().rowNo(2).columnNo(2).ticketStatus(TicketStatus.ORDERED).build();
        Ticket saveOperation = ticketRepository.save(savedFirst);
        saveOperation.setCustomer(customer);
        saveOperation.setRepertoire(repertoire);
        saveOperation.setPrice(price);
        ticketRepository.save(saveOperation);


        mockMvc.perform(get("/api/tickets/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should delete Ticket by id by Seller")
    void test6A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        Ticket savedFirst = Ticket.builder().rowNo(2).columnNo(2).ticketStatus(TicketStatus.ORDERED).build();
        Ticket saveOperation = ticketRepository.save(savedFirst);
        saveOperation.setCustomer(customer);
        saveOperation.setRepertoire(repertoire);
        saveOperation.setPrice(price);
        ticketRepository.save(saveOperation);

        mockMvc.perform(delete("/api/tickets/" + savedFirst.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method delete Ticket by id")
    void test6B() throws Exception {
        mockMvc.perform(delete("/api/tickets/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should cancel Ticket by id")
    void test7A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        Ticket savedFirst = Ticket.builder().rowNo(2).columnNo(2).ticketStatus(TicketStatus.ORDERED).build();
        Ticket saveOperation = ticketRepository.save(savedFirst);
        saveOperation.setCustomer(customer);
        saveOperation.setRepertoire(repertoire);
        saveOperation.setPrice(price);
        ticketRepository.save(saveOperation);

        mockMvc.perform(put("/api/tickets/" + savedFirst.getId() + "/cancellation")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method cancel Ticket by id")
    void test7B() throws Exception {
        mockMvc.perform(put("/api/tickets/1/cancellation")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should suspend Ticket by id")
    void test8A() throws Exception {
        // GIVEN
        Customer customer = customerRepository.save(getCustomer());
        Price price = priceRepository.save(getPrice());
        Movie movie = movieRepository.save(getMovie());
        CinemaHall cinemaHall = cinemaHallRepository.save(getCinemaHall());
        Repertoire repertoire = repertoireRepository.save(getRepertoire(cinemaHall, movie));
        employeeRepository.save(getEmployee());

        Ticket savedFirst = Ticket.builder().rowNo(2).columnNo(2).ticketStatus(TicketStatus.ORDERED).build();
        Ticket saveOperation = ticketRepository.save(savedFirst);
        saveOperation.setCustomer(customer);
        saveOperation.setRepertoire(repertoire);
        saveOperation.setPrice(price);
        ticketRepository.save(saveOperation);

        mockMvc.perform(put("/api/tickets/" + savedFirst.getId() + "/suspension")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method suspend Ticket by id")
    void test8B() throws Exception {
        mockMvc.perform(put("/api/tickets/1/suspension")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    private TicketDto getTicketDto(Long priceId, Long customerId, Long repertoireId) {
        return TicketDto.builder()
                .rowNo(5)
                .columnNo(5)
                .price(getPriceDto(priceId))
                .customerId(customerId)
                .repertoireId(repertoireId)
                .build();
    }

    private Price getPrice() {
        return Price.builder()
                .pricePln(new BigDecimal("10"))
                .priceValue(new BigDecimal("40"))
                .type(PriceType.NO_DISCOUNT)
                .currency(ForeignCurrency.USD)
                .build();
    }

    private PriceDto getPriceDto(Long priceId) {
        return PriceDto.builder()
                .id(priceId)
                .pricePln("10")
                .price("40")
                .type(PriceType.NO_DISCOUNT)
                .currency("USD")
                .build();
    }

    private Customer getCustomer() {
        return Customer.builder()
                .name("mockedName")
                .surname("mockedSurname")
                .password("mockedPassword")
                .email("test@gmail.com")
                .birthDate(LocalDate.now().minusYears(20))
                .blocked(false)
                .agreedWithPolicy(true)
                .build();
    }

    private Employee getEmployee() {
        return Employee.builder()
                .id(1L)
                .name("mockedName")
                .surname("mockedSurname")
                .password("mockedPassword1")
                .email("seller@gmail.com")
                .birthDate(LocalDate.now().minusYears(25))
                .activatedByManager(true)
                .cinema(getCinema())
                .build();
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .id(1L)
                .name("mockedCinema")
                .build();
    }

    private Repertoire getRepertoire(CinemaHall cinemaHall, Movie movie) {
        return Repertoire.builder()
                .id(1L)
                .dataTimeStart(LocalDateTime.now().plusDays(1))
                .movie(movie)
                .cinemaHall(cinemaHall)
                .build();
    }

    private Movie getMovie() {
        return Movie
                .builder()
                .title("mockedTitleDb")
                .description("mockedDescriptionDb")
                .duration(90)
                .price(new BigDecimal("40"))
                .releaseDate(LocalDate.of(2000, 1, 1))
                .movieUrl("https://www.youtube.com/watch?v=VzcoYmbsIa0")
                .posterUrl("www.mockedPostUrl.com")
                .genre(Genre.ACTION)
                .build();
    }

    private CinemaHall getCinemaHall() {
        return CinemaHall.builder()
                .name("mockedCinemaHall")
                .width(10)
                .height(10)
                .build();
    }
}
