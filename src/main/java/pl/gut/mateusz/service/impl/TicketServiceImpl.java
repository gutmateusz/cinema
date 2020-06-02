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
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.NotValidUserException;
import pl.gut.mateusz.exception.WrongRequestTicketException;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.TicketService;

import javax.persistence.EntityNotFoundException;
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
    public Ticket buyByInternet(Ticket ticket) throws NotFoundException {
        checkExistingEntities(ticket);
        ticket.setTicketStatus(TicketStatus.ORDERED);
        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public Ticket buyOnSite(Ticket ticket) throws NotFoundException {
        ticket = buyByInternet(ticket);
        ticket.setEmployee(getSeller());
        return ticketRepository.save(ticket);
    }

    private Employee getSeller() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository
                .findByEmailAndRolesContainsAndDeleted(email, "ROLE_SELLER", false);

        return optionalEmployee
                .orElseThrow(() -> new EntityNotFoundException("Given employee can not order ticket"));
    }

    private void checkExistingEntities(Ticket ticket) throws NotFoundException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(ticket.getRepertoire().getId(), false);
        Optional<Price> optionalPrice = priceRepository.findByIdAndDeleted((ticket.getPrice().getId()), false);

        checkTakenSeat(ticket.getRepertoire().getId(), ticket.getRowNo(), ticket.getColumnNo());

        if (optionalCustomer.isEmpty()) {
            throw new NotValidUserException("Given customer does not exist in database");
        }

        if (optionalRepertoire.isEmpty()) {
            throw new NotFoundRepertoireException("Given repertoire does not exist in database");
        }

        if (optionalPrice.isEmpty()) {
            throw new NotFoundException("Given price does not exist in database");
        }
    }

    private void checkTakenSeat(Long repertoireId, Integer rowNo, Integer colNo) {
        Optional<Ticket> takenSeat = ticketRepository.findByRepertoire_IdAndRowNoAndColumnNo(repertoireId, rowNo, colNo);

        if (takenSeat.isPresent()){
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

        return optionalTicket.orElseThrow(() -> new WrongRequestTicketException("Ticket with id " + id + " does not exist in data base"));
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
