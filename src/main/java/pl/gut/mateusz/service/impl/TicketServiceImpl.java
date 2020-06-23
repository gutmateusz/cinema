package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final RepertoireRepository repertoireRepository;
    private final PriceRepository priceRepository;


    @Override
    @Transactional
    public Ticket buyByInternet(Ticket ticket) throws NotFoundTicketException, NotFoundCustomerException, NotFoundRepertoireException {
        Customer customer = getLoggedCustomer();
        Ticket ticketToReturn = initializeTicket(ticket);
        ticket.setCustomer(customer);

        return ticketRepository.save(ticketToReturn);
    }

    @Override
    @Transactional
    public Ticket buyOnSite(Ticket ticket) throws NotFoundTicketException, NotFoundCustomerException, NotFoundRepertoireException, NotFoundEmployeeException {
        Customer customer = getCustomerById(ticket.getCustomer().getId());
        Employee seller = getLoggedSeller();
        Ticket ticketToReturn = initializeTicket(ticket);

        ticketToReturn.setCustomer(customer);
        ticketToReturn.setEmployee(seller);

        return ticketRepository.save(ticketToReturn);
    }

    @Override
    public Ticket getById(Long id) throws NotFountTicketException {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(id, false);

        return optionalTicket
                .orElseThrow(() -> new NotFountTicketException("Ticket does not exists in database"));
    }

    @Override
    @Transactional
    public Ticket update(Ticket ticket) throws NotFoundTicketException {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(ticket.getId(), false);

        return optionalTicket
                .map(ticketDb -> {
                    if (!ticketDb.getRowNo().equals(ticket.getRowNo()) || !ticketDb.getColumnNo().equals(ticket.getColumnNo())) {
                        try {
                            checkExistingTicketAndSeat(ticket);
                        } catch (NotFoundTicketException e) {
                            log.error("", e);
                        }
                    }
                    return ticketRepository.save(ticket);
                })
                .orElseThrow(() -> new NotFoundTicketException("Ticket does not exist in database"));
    }

    @Override
    public Page<Ticket> getPageByCustomerId(Long customerId, Pageable pageable) {
        return ticketRepository.findByCustomer_Id(customerId, pageable);
    }

    @Override
    public Set<Ticket> getAllByCustomerId(Long customerId) {
        return ticketRepository.findByCustomer_Id(customerId);
    }

    @Override
    public void deleteById(Long id) throws NotFountTicketException {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(id, false);

        optionalTicket
                .map(ticket -> {
                    ticket.setDeleted(true);
                    return ticketRepository.save(ticket);
                }).orElseThrow(() -> new NotFountTicketException("Ticket does not exists in database"));
    }

    @Override
    public void cancelTicket(Long id) throws NotFountTicketException {
        Optional<Ticket> ticketOptional = ticketRepository.findByIdAndDeleted(id, false);

        ticketOptional
                .filter(ticket -> ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getRepertoire().getDataTimeStart()) >= 8
                        && ticket.getTicketStatus().equals(TicketStatus.ORDERED))
                .map(ticket -> {
                    ticket.setTicketStatus(TicketStatus.CANCELED);
                    return ticketRepository.save(ticket);
                }).orElseThrow(() -> new NotFountTicketException("Ticket does not exists in database"));
    }

    @Override
    public void suspendTicket(Long id) throws NotFountTicketException {
        Optional<Ticket> ticketOptional = ticketRepository.findByIdAndDeleted(id, false);

        ticketOptional
                .filter(ticket -> ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getRepertoire().getDataTimeStart()) >= 8
                        && ticket.getTicketStatus().equals(TicketStatus.ORDERED))
                .map(ticket -> {
                    ticket.setTicketStatus(TicketStatus.SUSPENDED);
                    return ticketRepository.save(ticket);
                }).orElseThrow(() -> new NotFountTicketException("Ticket does not exists in database"));
    }

    private Customer getLoggedCustomer() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException("Customer does not exist"));
    }

    private Employee getLoggedSeller() throws NotFoundEmployeeException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository.findByEmailAndDeleted(email, false);

        return optionalEmployee
                .orElseThrow(() -> new NotFoundEmployeeException("Employee can not order ticket"));
    }

    private Customer getCustomerById(Long customerId) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        if (optionalCustomer.isEmpty()) {
            throw new NotFoundCustomerException("Customer does not exist in database");
        }
        return optionalCustomer.get();
    }

    private Ticket initializeTicket(Ticket ticket) throws NotFoundRepertoireException, NotFoundTicketException {
        Price price = getPrice(ticket.getPrice());
        Repertoire repertoire = getRepertoire(ticket.getRepertoire().getId());

        checkExistingTicketAndSeat(ticket);

        ticket.setPrice(price);
        ticket.setRepertoire(repertoire);
        ticket.setTicketStatus(TicketStatus.ORDERED);
        return ticket;
    }

    private Ticket checkExistingTicketAndSeat(Ticket ticket) throws NotFoundTicketException {
        Ticket ticketToReturn;
        Optional<Ticket> optionalTicket = ticketRepository
                .findByRepertoire_IdAndRowNoAndColumnNo(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo());

        if (optionalTicket.isEmpty()) {
            ticketToReturn = ticket;
        } else {
            throw new NotFoundTicketException("Ticket already exists in database");
        }
        return ticketToReturn;
    }

    private Price getPrice(Price price) {
        Optional<Price> optionalPrice = priceRepository
                .findByPricePlnAndPriceValueAndTypeAndCurrency(price.getPricePln(), price.getPriceValue(),
                        price.getType(), price.getCurrency());

        return optionalPrice
                .orElseGet(() -> priceRepository.save(price));
    }

    private Repertoire getRepertoire(Long repertoireId) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException("Repertoire does not exist in database"));
    }
}
