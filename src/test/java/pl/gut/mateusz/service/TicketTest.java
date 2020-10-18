package pl.gut.mateusz.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.enums.TicketStatus;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.impl.TicketServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class TicketTest {

    @Spy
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

    @Spy
    private Set<Ticket> ticketSet;

    @Spy
    private Page<Ticket> ticketPage;


    @Test
    @DisplayName("should throw exception if Seat is already taken")
    public void test1A() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();
        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(new Ticket()));

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should throw exception if Customer does not exist")
    public void test1B() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundCustomerException.class);
    }

    @Test
    @DisplayName("should throw exception if Price does not exist")
    public void test1CPrice() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundPriceException.class);
    }

    @Test
    @DisplayName("should throw exception if Repertoire does not exist")
    public void test1D() {
        // WHEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();


        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Price()));

        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());

        // GIVEN THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if size of CinemaHall is lower than expected")
    public void test1E() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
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
                .thenReturn(Optional.of(CinemaHall.builder().height(1).width(1).build()));

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should save ticket in database")
    public void test1F() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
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
                .thenReturn(Optional.of(getRepertoire().getCinemaHall()));

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Ticket ticketArg = invocation.getArgument(0);
            ticketArg.setId(1L);
            executed[0] = true;
            return ticketArg;
        }).when(ticketRepository).save(any());

        try {
            ticketService.buyByInternet(ticket);
        } catch (NotValidTicketException | NotFoundCustomerException
                | NotValidCinemaHallException | NotFoundRepertoireException | NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertTrue(executed[0], "ticket has not been saved");
    }

    @Test
    @DisplayName("should save ticket in database using Spy")
    public void test1FSpy() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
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
                .thenReturn(Optional.of(getRepertoire().getCinemaHall()));

        // WHEN
        try {
            ticketService.buyByInternet(ticket);
        } catch (NotValidTicketException | NotFoundCustomerException
                | NotValidCinemaHallException | NotFoundRepertoireException | NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(any());
    }

    @Test
    @DisplayName("should throw exception when Seat is already taken")
    public void test2A() {
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.buyOnSite(1L, ticket))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should throw exception if Customer does not exist")
    public void test2B() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();


        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(anyLong(), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundCustomerException.class);
    }

    @Test
    @DisplayName("should throw exception if Seller does not exist")
    public void test2C() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(new Customer()));


        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundEmployeeException.class);
    }

    @Test
    @DisplayName("should throw exception if Price does not exist")
    public void test2D() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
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

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundPriceException.class);
    }

    @Test
    @DisplayName("should throw exception if Repertoire does not exist")
    public void test2E() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire()
                        .getId(), ticket.getRowNo(), ticket.getColumnNo()))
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

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if size of CinemaHall is lower than expected")
    public void test2F() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire()
                        .getId(), ticket.getRowNo(), ticket.getColumnNo()))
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
                .thenReturn(Optional.of(getRepertoire()));

        when(cinemaHallRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(CinemaHall.builder().height(1).width(1).build()));

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should save on site ticket in database")
    public void test2G() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(Customer.builder().id(customerId).build()));

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getEmployee()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getPrice()));

        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getRepertoire()));

        when(cinemaHallRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getRepertoire().getCinemaHall()));

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Ticket ticketArg = invocation.getArgument(0);
            ticketArg.setId(1L);
            executed[0] = true;
            return ticketArg;
        }).when(ticketRepository).save(any());


        try {
            ticketService.buyOnSite(customerId,ticket);
        } catch (NotValidCinemaHallException | NotFoundRepertoireException | NotFoundEmployeeException | NotFoundCustomerException | NotValidTicketException | NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertTrue(executed[0], "ticket has not been saved");
    }

    @Test
    @DisplayName("should throw exception if ticket with given id does not exist")
    public void test3A() {
        // GIVEN
        var customerId = 1L;
        when(ticketRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.getById(customerId))
                .isInstanceOf(NotFountTicketException.class);
    }

    @Test
    @DisplayName("should return ticket")
    public void test4A() {
        // GIVEN
        var id = 1L;
        var ticket = Ticket.builder()
                .id(id)
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        when(ticketRepository.findByIdAndDeleted(eq(id), eq(false)))
                .thenReturn(Optional.of(ticket));

        // WHEN
        Ticket returnedTicket;
        try {
            returnedTicket = ticketService.getById(id);
        } catch (NotFountTicketException e) {
            fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(ticket, returnedTicket, "tickets are not the same");
    }


    @Test
    @DisplayName("should update seats in ticket")
    public void test5A() {
        // GIVEN
        var ticket = Ticket.builder()
                .id(1L)
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();
        var ticketDb = Ticket.builder()
                .id(1L)
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        when(ticketRepository.save(eq(ticket))).thenReturn(ticket);
        doAnswer(invocation -> Optional.of(ticketDb))
                .when(ticketRepository)
                .findByIdAndDeleted(eq(1L), eq(false));

        // WHEN
        Ticket savedTicket;
        try {
            savedTicket = ticketService.update(1L, ticket);
        } catch (NotValidTicketException | NotValidCinemaHallException | NotFountTicketException e) {
            fail("Unexpected exception", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(savedTicket, "savedTicket is null");
        Mockito.verify(ticketRepository).save(eq(ticket));
    }

    @Test
    @DisplayName("check if returns ticket page")
    public void test5Aa() {
        // when(ticketRepository.findByCustomer_Id(anyLong(), ))

        //ticketRepository.findByCustomer_Id(customerId, pageable);
    }


    @Test
    @DisplayName("method should mark ticket as deleted")
    public void test6A() {
        // GIVEN
        var ticketDb = Ticket.builder()
                .id(1L)
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .deleted(false)
                .build();

        when(ticketRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        when(ticketRepository.save(eq(ticketDb))).thenReturn(ticketDb);

        // WHEN
        try {
            ticketService.deleteById(1L);
        } catch (NotFountTicketException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(eq(ticketDb));
        Assertions.assertTrue(ticketDb.isDeleted(), "Ticked has not been soft deleted");
    }

    @Test
    @DisplayName("should throw exception if it is too late to cancel ticket")
    public void test7A() {
        // GIVEN
        var repertoire = Repertoire.builder()
                .id(1L)
                .dataTimeStart(LocalDateTime.now().plusHours(7))
                .build();
        var ticketDb = Ticket.builder()
                .id(1L)
                .columnNo(2)
                .rowNo(2)
                .repertoire(repertoire)
                .customer(getCustomer())
                .deleted(false)
                .build();

        when(ticketRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        // WHEN THEN
        assertThatThrownBy(() -> ticketService.cancelTicket(1L))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should cancel ticket")
    public void test7B() {
        // GIVEN
        var repertoire = Repertoire.builder()
                .id(1L)
                .dataTimeStart(LocalDateTime.now().plusHours(8).plusMinutes(1))
                .build();
        var ticketDb = Ticket.builder()
                .id(1L)
                .columnNo(2)
                .rowNo(2)
                .repertoire(repertoire)
                .customer(getCustomer())
                .ticketStatus(TicketStatus.ORDERED)
                .deleted(false)
                .build();

        when(ticketRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        // WHEN
        try {
            ticketService.cancelTicket(1L);
        } catch (NotValidTicketException | NotFountTicketException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(eq(ticketDb));
        Assertions.assertEquals(TicketStatus.CANCELED, ticketDb.getTicketStatus(), "Ticket has not been canceled");
    }

    @Test
    @DisplayName("should throw exception if it is to late to suspend ticket")
    public void test8A() {

    }

    @Test
    @DisplayName("should  suspend ticket")
    public void test8B() {

    }

    private Customer getCustomer() {
        return Customer.builder()
                .id(1L)
                .name("Customer")
                .surname("Customer")
                .email("customer@gmail.com")
                .birthDate(LocalDate.of(2000, 1, 1))
                .blocked(false)
                .build();
    }

    private Employee getEmployee() {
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
                .width(10)
                .height(10)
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
}
