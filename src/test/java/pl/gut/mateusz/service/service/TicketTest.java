package pl.gut.mateusz.service.service;

import org.apache.commons.compress.utils.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TicketTest {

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


    @Test
    @DisplayName("should throw exception if seat is already taken")
    void test1A() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();
        // WHEN
        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(new Ticket()));

        // THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should throw exception if customer does not exist")
    void test1B() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        // WHEN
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

        //THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundCustomerException.class);
    }

    @Test
    @DisplayName("should throw exception if price does not exist")
    void test1C() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();

        // WHEN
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

        // THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundPriceException.class);
    }

    @Test
    @DisplayName("should throw exception if repertoire does not exist")
    void test1D() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();
        // WHEN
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

        // THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if size of cinema hall is lower than expected")
    void test1E() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .price(getPrice())
                .build();

        // WHEN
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

        // THEN
        assertThatThrownBy(() -> ticketService.buyByInternet(ticket))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should add ticket and check if method has been invoked")
    void test1F() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        // WHEN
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

        // THEN
        Assertions.assertTrue(executed[0], "ticket has not been saved");
    }

    @Test
    @DisplayName("should add ticket and check if save method has been invoked")
    void test1G() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        // WHEN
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
    @DisplayName("should throw exception if seat is already taken in buyOnSite method")
    void test2A() {
        // GIVEN
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        // WHEN
        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(ticket));

        // WHEN
        assertThatThrownBy(() -> ticketService.buyOnSite(1L, ticket))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should throw exception if customer does not exist")
    void test2B() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        // WHEN
        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(anyLong(), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundCustomerException.class);
    }

    @Test
    @DisplayName("should throw exception if seller does not exist")
    void test2C() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .build();

        // WHEN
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

        //THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundEmployeeException.class);
    }

    @Test
    @DisplayName("should throw exception if price does not exist")
    void test2D() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        // WHEN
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

        //THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundPriceException.class);
    }

    @Test
    @DisplayName("should throw exception if repertoire does not exist")
    void test2E() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        // WHEN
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

        //THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if size of cinema hall is lower than expected")
    void test2F() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        // WHEN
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

        // THEN
        assertThatThrownBy(() -> ticketService.buyOnSite(customerId, ticket))
                .isInstanceOf(NotValidCinemaHallException.class);
    }

    @Test
    @DisplayName("should add ticket by buyOnSite method and check if method has been invoked")
    void test2G() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        // WHEN
        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByIdAndDeleted(customerId, false))
                .thenReturn(Optional.of(getCustomer()));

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
            ticketService.buyOnSite(customerId, ticket);
        } catch (NotValidCinemaHallException | NotFoundRepertoireException | NotFoundEmployeeException
                | NotFoundCustomerException | NotValidTicketException | NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "ticket has not been saved");
    }

    @Test
    @DisplayName("should add ticket by buyOnSite and check if save method has been invoked")
    void test2H() {
        // GIVEN
        var customerId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .price(getPrice())
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        // WHEN
        when(ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket
                        .getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByIdAndDeleted(customerId, false))
                .thenReturn(Optional.of(getCustomer()));

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getEmployee()));

        when(priceRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getPrice()));

        when(repertoireRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getRepertoire()));

        when(cinemaHallRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getRepertoire().getCinemaHall()));


        try {
            ticketService.buyOnSite(customerId, ticket);
        } catch (NotValidCinemaHallException | NotFoundRepertoireException | NotFoundEmployeeException
                | NotFoundCustomerException | NotValidTicketException | NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(any());
    }

    @Test
    @DisplayName("should throw exception ticket does not exist")
    void test3A() {
        // GIVEN
        var customerId = 1L;

        // WHEN
        when(ticketRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> ticketService.getById(customerId))
                .isInstanceOf(NotFountTicketException.class);
    }

    @Test
    @DisplayName("should return correct ticket")
    void test3B() {
        // GIVEN
        var id = 1L;
        var ticket = Ticket.builder()
                .id(id)
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        // WHEN
        when(ticketRepository.findByIdAndDeleted(eq(id), eq(false)))
                .thenReturn(Optional.of(ticket));

        Ticket returnedTicket;
        try {
            returnedTicket = ticketService.getById(id);
        } catch (NotFountTicketException e) {
            fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(ticket, returnedTicket);
    }

    @Test
    @DisplayName("should throw exception if ticket does for changeSeats method")
    void test4A() {
        // GIVEN
        var ticketId = 1L;
        var ticket = Ticket.builder()
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        // WHEN
        when(ticketRepository.findByIdAndDeleted(anyLong(), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> ticketService.changeSeats(ticketId, ticket))
                .isInstanceOf(NotFountTicketException.class);
    }

    @Test
    @DisplayName("should throw exception if cinema hall size is lower than expected in changeSeats method")
    void test4B() {
        // GIVEN
        var ticketId = 1L;

        var ticket = Ticket.builder()
                .columnNo(7)
                .rowNo(7)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        var ticketDb = Ticket.builder()
                .columnNo(6)
                .rowNo(7)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        // WHEN
        when(ticketRepository.findByIdAndDeleted(eq(ticketId), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        when(cinemaHallRepository.findByIdAndDeleted(eq(1L), eq(false)))
                .thenReturn(Optional.of(CinemaHall.builder().id(1L).height(1).width(1).build()));

        // THEN
        assertThatThrownBy(() -> ticketService.changeSeats(ticketId, ticket))
                .isInstanceOf(NotValidCinemaHallException.class);
    }


    @Test
    @DisplayName("should throw exception if seat in already taken")
    void test4C() {
        // GIVEN
        var ticketId = 1L;

        var ticket = Ticket.builder()
                .columnNo(7)
                .rowNo(7)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        var ticketDb = Ticket.builder()
                .columnNo(6)
                .rowNo(7)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .price(getPrice())
                .build();

        // WHEN
        when(ticketRepository.findByIdAndDeleted(eq(ticketId), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        when(cinemaHallRepository.findByIdAndDeleted(eq(1L), eq(false)))
                .thenReturn(Optional.of(CinemaHall.builder().id(1L).height(10).width(10).build()));

        when(ticketRepository.findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo()))
                .thenReturn(Optional.of(ticketDb));

        // THEN
        assertThatThrownBy(() -> ticketService.changeSeats(ticketId, ticket))
                .isInstanceOf(NotValidTicketException.class);
    }


    @Test
    @DisplayName("should check if updated ticket is not null and save method has been invoked only once")
    void test4D() {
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
                .columnNo(3)
                .rowNo(3)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .build();

        ticketDb.setColumnNo(ticket.getColumnNo());
        ticketDb.setRowNo(ticket.getRowNo());

        // WHEN
        when(ticketRepository.save(eq(ticketDb))).thenReturn(ticket);
        doAnswer(invocation -> Optional.of(ticketDb))
                .when(ticketRepository)
                .findByIdAndDeleted(eq(1L), eq(false));

        Ticket savedTicket;
        try {
            savedTicket = ticketService.changeSeats(ticketDb.getId(), ticket);
        } catch (NotValidTicketException | NotValidCinemaHallException | NotFountTicketException e) {
            fail("Unexpected exception", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(savedTicket, "savedTicket is null");
        Mockito.verify(ticketRepository).save(eq(ticketDb));
    }

    @Test
    @DisplayName("should check if method returns correct ticket number on ticket by customer")
    void test5A() {
        // GIVEN
        var customerId = 1L;

        Page<Ticket> foundPage = new PageImpl<>(getTicketList());
        when(ticketRepository.findByCustomer_Id(eq(customerId), any()))
                .thenReturn(foundPage);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        Page<Ticket> foundPageResult = ticketService.getPageByCustomerId(customerId, pageable);

        // THEN
        Assertions.assertEquals(2, foundPageResult.getSize());
    }

    @Test
    @DisplayName("should check if method returns incorrect ticket number on ticket by customer")
    void test5B() {
        // GIVEN
        var customerId = 1L;

        Page<Ticket> foundPage = new PageImpl<>(getTicketList());
        when(ticketRepository.findByCustomer_Id(eq(customerId), any()))
                .thenReturn(foundPage);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        Page<Ticket> foundPageResult = ticketService.getPageByCustomerId(customerId, pageable);

        // THEN
        Assertions.assertNotEquals(20, foundPageResult.getSize());
    }

    @Test
    @DisplayName("should check if returned ticket number is correct by customer")
    void test5C() {
        // GIVEN
        var customerId = 1L;

        Page<Ticket> foundPage = new PageImpl<>(Lists.newArrayList());
        when(ticketRepository.findByCustomer_Id(eq(customerId), any(Pageable.class)))
                .thenReturn(foundPage);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        Page<Ticket> returnFoundPage = ticketService.getPageByCustomerId(customerId, pageable);

        // THEN
        Assertions.assertEquals(0, returnFoundPage.getSize(), "customer should have 0 bought tickets");
    }

    @Test
    @DisplayName("method should throw exception if ticket does not exist")
    void test6A() {
        // GIVEN
        var customerId = 1L;

        // WHEN
        when(ticketRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> ticketService.deleteById(customerId))
                .isInstanceOf(NotFountTicketException.class);
    }

    @Test
    @DisplayName("should check if deleted ticket has been deleted and save method has been invoked only once")
    void test6B() {
        // GIVEN
        var ticketId = 1L;
        var ticketDb = Ticket.builder()
                .id(ticketId)
                .columnNo(2)
                .rowNo(2)
                .repertoire(getRepertoire())
                .customer(getCustomer())
                .deleted(false)
                .build();

        // WHEN
        when(ticketRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        when(ticketRepository.save(eq(ticketDb))).thenReturn(ticketDb);

        try {
            ticketService.deleteById(ticketId);
        } catch (NotFountTicketException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(eq(ticketDb));
        Assertions.assertTrue(ticketDb.isDeleted(), "Ticked has not been soft deleted");
    }

    @Test
    @DisplayName("should throw exception if it is too late to cancel ticket")
    void test6C() {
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

        // WHEN
        when(ticketRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        // THEN
        assertThatThrownBy(() -> ticketService.cancelTicket(1L))
                .isInstanceOf(NotValidTicketException.class);
    }

    @Test
    @DisplayName("should cancel ticket, return correct status and invoke save method only once")
    void test6D() {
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

        // WHEN
        when(ticketRepository.findByIdAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(ticketDb));

        try {
            ticketService.cancelTicket(1L);
        } catch (NotValidTicketException | NotFountTicketException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(eq(ticketDb));
        Assertions.assertEquals(TicketStatus.CANCELED, ticketDb.getTicketStatus(), "ticket has not been canceled");
    }

    @Test
    @DisplayName("should cancel ticket, return correct status and invoke save method only once")
    void test6E() {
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
            ticketService.suspendTicket(1L);
        } catch (NotFountTicketException e) {
            fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(ticketRepository).save(eq(ticketDb));
        Assertions.assertEquals(TicketStatus.SUSPENDED, ticketDb.getTicketStatus(), "ticket has not been suspended");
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
                .width(5)
                .height(5)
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

    private List<Ticket> getTicketList() {
        return List.of(
                Ticket.builder()
                        .rowNo(2)
                        .columnNo(2)
                        .ticketStatus(TicketStatus.ORDERED)
                        .price(getPrice())
                        .customer(getCustomer())
                        .employee(getEmployee())
                        .repertoire(getRepertoire())
                        .build(),
                Ticket.builder()
                        .rowNo(3)
                        .columnNo(2)
                        .ticketStatus(TicketStatus.ORDERED)
                        .price(getPrice())
                        .customer(getCustomer())
                        .employee(getEmployee())
                        .repertoire(getRepertoire())
                        .build());
    }
}
