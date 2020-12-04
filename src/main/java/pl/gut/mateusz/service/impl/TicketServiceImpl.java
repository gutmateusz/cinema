package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.enums.TicketStatus;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.TicketService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static pl.gut.mateusz.service.impl.CustomerServiceImpl.CUSTOMER_DOES_NOT_EXIST_IN_DATABASE;
import static pl.gut.mateusz.service.impl.EmployeeServiceImpl.EMPLOYEE_DOES_NOT_EXIST_IN_DATABASE;
import static pl.gut.mateusz.service.impl.PriceServiceImpl.PRICE_DOES_NOT_EXIST_IN_DATABASE;
import static pl.gut.mateusz.service.impl.RepertoireServiceImpl.REPERTOIRE_DOES_NOT_EXIST_IN_DATABASE;


@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    public static final String TICKET_DOES_NOT_EXIST_IN_DATABASE = "Ticket does not exist in database";
    private final TicketRepository ticketRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final RepertoireRepository repertoireRepository;
    private final PriceRepository priceRepository;
    private final CinemaHallRepository cinemaHallRepository;


    @Transactional(rollbackFor = {
            NotValidTicketException.class, NotFoundCustomerException.class,
            NotValidCinemaHallException.class, NotFoundRepertoireException.class,
            NotFoundPriceException.class})
    @Override()
    public Ticket buyByInternet(Ticket ticket) throws NotValidTicketException, NotFoundCustomerException,
            NotValidCinemaHallException, NotFoundRepertoireException, NotFoundPriceException {

        checkExistingTicketAndSeat(ticket);

        Customer customer = getLoggedCustomer();
        Ticket ticketToSave = getTicketDetails(ticket);

        ticketToSave.setCustomer(customer);

        return ticketRepository.save(ticketToSave);
    }

    @Transactional(rollbackFor = {
            NotValidCinemaHallException.class, NotFoundRepertoireException.class,
            NotFoundEmployeeException.class, NotFoundCustomerException.class,
            NotValidTicketException.class, NotFoundPriceException.class})
    @Override
    public Ticket buyOnSite(Long customerId, Ticket ticket) throws NotValidCinemaHallException, NotFoundRepertoireException,
            NotFoundEmployeeException, NotFoundCustomerException, NotValidTicketException, NotFoundPriceException {

        checkExistingTicketAndSeat(ticket);

        Ticket ticketToReturn;
        Customer customer = getCustomerById(customerId);
        Employee seller = getLoggedSeller();

        ticketToReturn = getTicketDetails(ticket);
        ticketToReturn.setCustomer(customer);
        ticketToReturn.setEmployee(seller);

        return ticketRepository.save(ticketToReturn);
    }

    @Override
    public Ticket getById(Long id) throws NotFountTicketException {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(id, false);

        return optionalTicket
                .orElseThrow(() -> new NotFountTicketException(TICKET_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Transactional(rollbackFor = {
            NotValidTicketException.class, NotValidCinemaHallException.class, NotFountTicketException.class
    })
    @Override
    public Ticket changeSeats(Long ticketId, Ticket ticket) throws NotValidTicketException, NotValidCinemaHallException,
            NotFountTicketException {

        Ticket ticketFromDb = getById(ticketId);

        if (!ticketFromDb.getColumnNo().equals(ticket.getColumnNo()) || !ticketFromDb.getRowNo().equals(ticket.getRowNo())) {
            checkCinemaHallSize(ticketFromDb.getRepertoire().getCinemaHall().getId(), ticket.getRowNo(), ticket.getColumnNo());
            checkExistingTicketAndSeat(ticket);
        }
        ticketFromDb.setRowNo(ticket.getRowNo());
        ticketFromDb.setColumnNo(ticket.getColumnNo());

        if (ticket.getEmployee() != null) {
            ticketFromDb.setEmployee(ticket.getEmployee());

        }
        return ticketRepository.save(ticketFromDb);
    }

    @Override
    public Page<Ticket> getPageByCustomerId(Long customerId, Pageable pageable) {
        return ticketRepository.findByCustomer_Id(customerId, pageable);
    }

    @Override
    public void deleteById(Long id) throws NotFountTicketException {
        Ticket ticket = getById(id);
        ticket.setDeleted(true);

        ticketRepository.save(ticket);
    }

    @Override
    public void cancelTicket(Long id) throws NotValidTicketException, NotFountTicketException {
        Ticket ticket = getById(id);


        if (ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getRepertoire().getDataTimeStart()) >= 8
                && ticket.getTicketStatus().equals(TicketStatus.ORDERED)) {
            ticket.setTicketStatus(TicketStatus.CANCELED);
        } else {
            throw new NotValidTicketException("Too late to cancel ticket");
        }

        ticketRepository.save(ticket);
    }

    @Override
    public void suspendTicket(Long id) throws NotFountTicketException {
        Ticket ticket = getById(id);
        ticket.setTicketStatus(TicketStatus.SUSPENDED);

        ticketRepository.save(ticket);
    }

    private Customer getLoggedCustomer() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Employee getLoggedSeller() throws NotFoundEmployeeException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository.findByEmailAndDeleted(email, false);

        return optionalEmployee
                .orElseThrow(() -> new NotFoundEmployeeException(EMPLOYEE_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Customer getCustomerById(Long customerId) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        if (optionalCustomer.isEmpty()) {
            throw new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE);
        }
        return optionalCustomer.get();
    }

    private Ticket getTicketDetails(Ticket ticket) throws NotValidCinemaHallException, NotFoundRepertoireException,
            NotFoundPriceException {

        Price price = getPrice(ticket.getPrice().getId());
        Repertoire repertoire = getRepertoire(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo());
        checkCinemaHallSize(repertoire.getCinemaHall().getId(), ticket.getRowNo(), ticket.getColumnNo());

        ticket.setPrice(price);
        ticket.setRepertoire(repertoire);
        ticket.setTicketStatus(TicketStatus.ORDERED);
        return ticket;
    }

    private void checkExistingTicketAndSeat(Ticket ticket) throws NotValidTicketException {
        Optional<Ticket> optionalTicket = ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo());

        if (optionalTicket.isPresent()) {
            throw new NotValidTicketException("Given seat is already in use");
        }
    }

    private Price getPrice(Long priceId) throws NotFoundPriceException {
        Optional<Price> optionalPrice = priceRepository.findByIdAndDeleted(priceId, false);

        return optionalPrice
                .orElseThrow(() -> new NotFoundPriceException(PRICE_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Repertoire getRepertoire(Long repertoireId, Integer rowNo, Integer colNo) throws NotFoundRepertoireException, NotValidCinemaHallException {
        Repertoire repertoireToReturn;
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        if (optionalRepertoire.isPresent()) {
            repertoireToReturn = optionalRepertoire.get();
            checkCinemaHallSize(repertoireToReturn.getCinemaHall().getId(), rowNo, colNo);
        } else {
            throw new NotFoundRepertoireException(REPERTOIRE_DOES_NOT_EXIST_IN_DATABASE);
        }

        return repertoireToReturn;
    }

    private void checkCinemaHallSize(Long cinemaHallId, Integer rowNo, Integer columnNo) throws NotValidCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(cinemaHallId, false);

        if (optionalCinemaHall.isPresent()) {
            CinemaHall cinemaHall = optionalCinemaHall.get();

            if (cinemaHall.getWidth().compareTo(rowNo) < 0 || cinemaHall.getHeight().compareTo(columnNo) < 0) {
                throw new NotValidCinemaHallException("Size of the cinema hall is lower than requested");
            }
        }
    }
}
