package pl.gut.mateusz.service;

import javassist.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Ticket;

import java.util.Set;

public interface TicketService {

    Ticket buyByInternet(Ticket ticket) throws NotFoundException;

    Ticket buyOnSite(Ticket ticket) throws NotFoundException;

    Ticket update(Ticket ticket) throws NotFoundException;

    Ticket getById(Long id);

    Page<Ticket> getPageByCustomerId(Long customerId, Pageable pageable);

    Set<Ticket> getAllByCustomerId(Long customerId);

    void deleteById(Long id);

    void cancelTicket(Long id);

    void suspendTicket(Long id);

    void markTicketStarted();
}
