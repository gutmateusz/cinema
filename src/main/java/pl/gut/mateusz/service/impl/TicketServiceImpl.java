package pl.gut.mateusz.service.impl;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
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
    public Ticket buyByInternet(Ticket ticket) {
        Customer customer = checkCustomer();
        customer.getTickets().add(ticket);
        ticket.setCustomer(customer);

        getExistingEntities(ticket);

        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public Ticket buyOnSite(Ticket ticket) {
        Customer customer = getCustomer(ticket.getCustomer().getId());
        customer.getTickets().add(ticket);
        ticket.setCustomer(customer);

        Employee employee = getLoggedSeller();
        employee.getTickets().add(ticket);
        ticket.setEmployee(employee);

        getExistingEntities(ticket);

        return ticketRepository.save(ticket);
    }

    private Employee getLoggedSeller() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository
                .findByEmailAndRolesContainsAndDeleted(email, "ROLE_SELLER", false);

        return optionalEmployee
                .orElseThrow(() -> new NotValidEmployeeException("Given employee can not order ticket"));
    }

    private void getExistingEntities(Ticket ticket) {
        checkTakenSeat(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo());

        Repertoire repertoire = checkRepertoire(ticket.getRepertoire().getId());
        repertoire.getTickets().add(ticket);
        ticket.setRepertoire(repertoire);

        Price price = checkPrice(ticket.getPrice().getId());
        price.getTickets().add(ticket);
        ticket.setPrice(price);

        ticket.setTicketStatus(TicketStatus.ORDERED);
    }

    private Customer checkCustomer() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        if (optionalCustomer.isEmpty()) {
            throw new NotValidUserException("Given customer does not exist in database");
        }
        return optionalCustomer.get();
    }

    private Customer getCustomer(Long customerId) {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        if (optionalCustomer.isEmpty()) {
            throw new NotValidUserException("Given customer does not exist in database");
        }
        return optionalCustomer.get();
    }

    private Repertoire checkRepertoire(Long repertoireId) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);
        if (optionalRepertoire.isEmpty()) {
            throw new NotFoundRepertoireException("Given repertoire does not exist in database");
        }
        return optionalRepertoire.get();
    }

    private Price checkPrice(Long priceId) {
        Optional<Price> optionalPrice = priceRepository.findByIdAndDeleted(priceId, false);
        if (optionalPrice.isEmpty()) {
            throw new NotValidPriceException("Given price does not exist in database");
        }
        return optionalPrice.get();
    }

    private void checkTakenSeat(Long repertoireId, Integer rowNo, Integer colNo) {
        Optional<Ticket> takenSeat = ticketRepository.findByRepertoire_IdAndRowNoAndColumnNo(repertoireId, rowNo, colNo);

        if (takenSeat.isPresent()) {
            throw new WrongRequestTicketException("Given seat is taken by other user");
        }
    }

    @Override
    @Transactional
    public Ticket update(Ticket ticket) throws NotFoundException {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(ticket.getId(), false);

        return optionalTicket
                .map(ticketDb -> {

                    if (!ticketDb.getRowNo().equals(ticket.getRowNo()) || !ticketDb.getColumnNo().equals(ticket.getColumnNo())) {
                        checkTakenSeat(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo());
                    }

                    ticket.setTicketStatus(ticketDb.getTicketStatus());
                    ticket.setCreatedBy(ticketDb.getCreatedBy());
                    ticket.setCreatedDate(ticketDb.getCreatedDate());
                    ticket.setPrice(ticketDb.getPrice());
                    ticket.setRepertoire(ticketDb.getRepertoire());
                    ticket.setCustomer(ticketDb.getCustomer());

                    return ticketRepository.save(ticket);
                })
                .orElseThrow(() -> new NotFoundException("Given ticket does not exist in database"));

    }

    @Override
    public Ticket getById(Long id) {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(id, false);

        return optionalTicket
                .orElseThrow(() -> new WrongRequestTicketException("Ticket with id " + id + " does not exist in data base"));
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
    public void deleteById(Long id) {
        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(id, false);

        optionalTicket.ifPresent(ticket -> {
            ticket.setDeleted(true);
            ticketRepository.save(ticket);
        });
    }

    @Override
    public void cancelTicket(Long id) {
        Optional<Ticket> ticketOptional = ticketRepository.findByIdAndDeleted(id, false);

        ticketOptional
                .filter(ticket -> ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getRepertoire().getStart()) >= 8
                        && ticket.getTicketStatus().equals(TicketStatus.ORDERED))
                .ifPresent(ticket -> {
                    ticket.setTicketStatus(TicketStatus.CANCELED);
                    ticketRepository.save(ticket);
                });
    }

    @Override
    public void suspendTicket(Long id) {
        Optional<Ticket> ticketOptional = ticketRepository.findByIdAndDeleted(id, false);

        ticketOptional
                .filter(ticket -> ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getRepertoire().getStart()) >= 8
                        && ticket.getTicketStatus().equals(TicketStatus.ORDERED))
                .ifPresent(ticket -> {
                    ticket.setTicketStatus(TicketStatus.SUSPENDED);
                    ticketRepository.save(ticket);
                });
    }

    @Scheduled(fixedRate = 1000 * 60)
    @Override
    public void markTicketStarted() {
        Set<Ticket> tickets = ticketRepository.findByRepertoireStartBeforeAndTicketStatus(LocalDateTime.now(), TicketStatus.ORDERED);

        tickets.forEach(ticket -> {
            ticket.setTicketStatus(TicketStatus.USED);
            ticketRepository.save(ticket);
        });
    }
}
