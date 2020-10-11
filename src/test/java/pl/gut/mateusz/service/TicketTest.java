package pl.gut.mateusz.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.impl.TicketServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class TicketTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private RepertoireRepository repertoireRepository;

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private TicketServiceImpl ticketService;

    public Customer getCustomer() {

        return Customer.builder()
                .id(1L)
                .name("Customer")
                .surname("Customer")
                .email("customer@gmail.com")
                .birthDate(LocalDate.of(2000, 1, 1))
                .blocked(false)
                .build();
    }

    public Employee getEmployee() {
        return Employee.builder()
                .id(1L)
                .name("Employee")
                .surname("Employee")
                .email("employee@gmail.com")
                .birthDate(LocalDate.of(2000, 1, 1))
                .blocked(false)
                .build();
    }

    private Repertoire getRepertoire() {
        var movie = Movie.builder()
                .id(1L)
                .build();
        var cinemaHall = CinemaHall.builder()
                .id(1L)
                .build();

        return Repertoire.builder()
                .id(1L)
                .dataTimeStart(LocalDateTime.now().plusHours(2))
                .movie(movie)
                .cinemaHall(cinemaHall)
                .build();
    }

    private Price getPrice() {
        return Price.builder()
                .id(1L)
                .priceValue(new BigDecimal("10"))
                .pricePln(new BigDecimal("3"))
                .build();
    }


    @Test
    @DisplayName("should throw exception if Seat is already taken in save method")
    public void test1A() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(ticket));


        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should throw exception if Customer does not exist")
    public void test1B() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundCustomerException.class);
    }


    @Test
    @DisplayName("should throw exception if Price does not exist")
    public void test1CPrice() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundPriceException.class);
    }


    @Test
    @DisplayName("should throw exception if Repertoire does not exist")
    public void test1D() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();


        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock); /* do 144 linijki*/

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Price()));

        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundRepertoireException.class);

    }

    @Test
    @DisplayName("should throw exception if CinemaHall does not exist")
    public void test1E() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();


        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getCustomer()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getPrice()));

        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getRepertoire()));

        when(cinemaHallRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(CinemaHall.builder().height(-2).width(-2).build()));


        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should throw exception when Seat is taken")
    public void test2A() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(ticket));


        assertThatThrownBy(() -> ticketService.buyOnSite(-2L, ticket))
                .isInstanceOf(NotValidTicketException.class);

    }

    @Test
    @DisplayName("should throw exception if Customer does not exist")
    public void test2B() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();


        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyOnSite(-2L, ticket))
                .isInstanceOf(NotFoundCustomerException.class);

    }

    @Test
    @DisplayName("should throw exception if Seller does not exist")
    public void test2C() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();


        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));


        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyOnSite(-2L, ticket))
                .isInstanceOf(NotFoundEmployeeException.class);
    }


    @DisplayName("should throw exception if Price does not exist")
    public void test2D() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));


        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Employee()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyOnSite(-2L, ticket))
                .isInstanceOf(NotFoundPriceException.class);

    }

    @Test
    @DisplayName("should throw exception if Repertoire does not exist")
    public void test2E() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));


        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Employee()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Price()));


        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.buyOnSite(-2L, ticket))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if CinemaHall is too small")
    public void test2F() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());
        when(customerRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));


        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Employee()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());


        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Repertoire()));

        when(cinemaHallRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(CinemaHall.builder().id(1L).build()));

        assertThatThrownBy(() -> ticketService.buyOnSite(-2L, ticket))
                .isInstanceOf(NotValidCinemaHallException.class);

    }
}
