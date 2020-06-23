package pl.gut.mateusz.service;

import javassist.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.exception.*;

import java.util.Set;

public interface TicketService {

    Ticket buyByInternet(Ticket ticket) throws NotFoundTicketException, NotFoundCustomerException, NotFoundRepertoireException;

    Ticket buyOnSite(Ticket ticket) throws NotFoundTicketException, NotFoundCustomerException, NotFoundRepertoireException, NotFoundEmployeeException;

    Ticket update(Ticket ticket) throws NotFoundTicketException;

    Ticket getById(Long id) throws NotFountTicketException;

    Page<Ticket> getPageByCustomerId(Long customerId, Pageable pageable);

    Set<Ticket> getAllByCustomerId(Long customerId);

    void deleteById(Long id) throws NotFountTicketException;

    void cancelTicket(Long id) throws NotFountTicketException;

    void suspendTicket(Long id) throws NotFountTicketException;

}
